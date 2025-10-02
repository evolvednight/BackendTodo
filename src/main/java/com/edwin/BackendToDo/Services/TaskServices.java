package com.edwin.BackendToDo.Services;


import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import ch.qos.logback.core.net.SyslogOutputStream;
import com.edwin.BackendToDo.model.Todo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.edwin.BackendToDo.model.Task;
import com.edwin.BackendToDo.model.ot.TextOperation;
import com.edwin.BackendToDo.model.ot.TextOpComponent;
import com.edwin.BackendToDo.repository.TaskRepository;

@Service
public class TaskServices {

	@Autowired
	TaskRepository taskRepository;

	@Autowired(required = false)
	SimpMessagingTemplate messagingTemplate;

	// Simple in-memory per-task operation history/versioning for OT on description
	private final ConcurrentMap<Integer, List<TextOperation>> taskOpHistory = new ConcurrentHashMap<>();
	
	public List<Task> getAllTasks() {
		List<Task> allTask = taskRepository.findAll();
		return allTask;
	}
	
	public void createTask(Task task) {
		if (task.getLastUpdatedAt() == null) {
			task.setLastUpdatedAt(new Date());
		}
		// initialize version for new tasks
		if (task.getVersion() == 0L) {
			task.setVersion(1L);
		}
		taskRepository.save(task);
		broadcastTaskChange(task);
	}
	
	public Task getTaskByTaskId(int taskId) {
		Task task = taskRepository.findTaskByTaskId(taskId);
		return task;
	}

	public List<Task> getTodayTask() {
		List<Task> todayTask = new ArrayList<>();
		return todayTask;
	}

	/**
	 * Merge remote task into local using LWW with version tiebreaker.
	 */
	public Task mergeTask(Task incoming) {
		Task existing = taskRepository.findTaskByTaskId(incoming.getTaskId());
		if (existing == null) {
			// Treat as create
			if (incoming.getLastUpdatedAt() == null) {
				incoming.setLastUpdatedAt(new Date());
			}
			if (incoming.getVersion() == 0L) {
				incoming.setVersion(1L);
			}
			taskRepository.save(incoming);
			return incoming;
		}

		Date existingTime = existing.getLastUpdatedAt();
		Date incomingTime = incoming.getLastUpdatedAt();
		long existingVersion = existing.getVersion();
		long incomingVersion = incoming.getVersion();

		boolean incomingWins = false;
		if (existingTime == null && incomingTime != null) {
			incomingWins = true;
		} else if (existingTime != null && incomingTime == null) {
			incomingWins = false;
		} else if (existingTime == null && incomingTime == null) {
			incomingWins = incomingVersion > existingVersion;
		} else {
			int cmp = incomingTime.compareTo(existingTime);
			if (cmp > 0) incomingWins = true;
			else if (cmp < 0) incomingWins = false;
			else incomingWins = incomingVersion > existingVersion;
		}

		if (incomingWins) {
			// apply incoming state
			existing.setDescription(incoming.getDescription());
			existing.setComplete(incoming.getComplete());
			existing.setDate(incoming.getDate());
			existing.setFinishDate(incoming.getFinishDate());
			existing.setId(incoming.getId());
			existing.setLastUpdatedAt(incoming.getLastUpdatedAt());
			existing.setLastUpdatedBy(incoming.getLastUpdatedBy());
			existing.setVersion(incoming.getVersion());
			taskRepository.save(existing);
			broadcastTaskChange(existing);
		}
		return existing;
	}

	/**
	 * Update a task locally and bump CRDT metadata.
	 */
	public Task updateTaskLocally(Task update, String updaterId) {
		Task existing = taskRepository.findTaskByTaskId(update.getTaskId());
		if (existing == null) {
			throw new IllegalArgumentException("Task not found: " + update.getTaskId());
		}
		if (update.getDescription() != null) existing.setDescription(update.getDescription());
		existing.setComplete(update.getComplete());
		if (update.getDate() != null) existing.setDate(update.getDate());
		existing.setFinishDate(update.getFinishDate());
		// bump metadata
		existing.setLastUpdatedAt(new Date());
		existing.setLastUpdatedBy(updaterId);
		existing.setVersion(existing.getVersion() + 1);
		taskRepository.save(existing);
		broadcastTaskChange(existing);
		return existing;
	}

	private void broadcastTaskChange(Task task) {
		if (messagingTemplate == null) return;
		// broadcast to list subscribers and per-task channel
		messagingTemplate.convertAndSend("/topic/tasks", task);
		messagingTemplate.convertAndSend("/topic/tasks/" + task.getTaskId(), task);
	}

	/**
	 * Apply a text OT operation to the task description.
	 * Transforms against unseen ops and updates the stored task.
	 */
	public synchronized Task applyDescriptionOperation(int taskId, TextOperation incoming, String actorId) {
		Task existing = taskRepository.findTaskByTaskId(taskId);
		if (existing == null) {
			throw new IllegalArgumentException("Task not found: " + taskId);
		}
		String current = existing.getDescription() != null ? existing.getDescription() : "";
		List<TextOperation> history = taskOpHistory.computeIfAbsent(taskId, k -> new ArrayList<>());
		long serverVersion = history.size();

		// Transform incoming op against operations the client hasn't seen
		TextOperation transformed = transformAgainstHistory(incoming, history, incoming.getBaseVersion());
		String updated = applyOperation(current, transformed);

		existing.setDescription(updated);
		existing.setLastUpdatedAt(new Date());
		existing.setLastUpdatedBy(actorId);
		existing.setVersion(existing.getVersion() + 1);
		taskRepository.save(existing);

		// append to history
		history.add(transformed);
		broadcastTaskChange(existing);
		return existing;
	}

	private TextOperation transformAgainstHistory(TextOperation incoming, List<TextOperation> history, long base) {
		TextOperation x = incoming;
		for (int i = (int) base; i < history.size(); i++) {
			x = transform(x, history.get(i));
		}
		return x;
	}

	// Very minimal transform for Insert/Delete/Retain components
	private TextOperation transform(TextOperation a, TextOperation b) {
		TextOperation out = new TextOperation();
		out.setClientId(a.getClientId());
		out.setBaseVersion(a.getBaseVersion());
		int ai = 0, bi = 0;
		int aIndex = 0, bIndex = 0;
		List<TextOpComponent> aOps = a.getOps();
		List<TextOpComponent> bOps = b.getOps();
		while (ai < aOps.size() && bi < bOps.size()) {
			TextOpComponent ao = aOps.get(ai);
			TextOpComponent bo = bOps.get(bi);
			if (bo.getType() == TextOpComponent.Type.RETAIN) {
				int n = bo.getCount();
				consumeRetain(out, ao, n);
				advance(aOps, ai, ao, n);
				bIndex += n;
				bi++;
				continue;
			}
			if (bo.getType() == TextOpComponent.Type.INSERT) {
				// remote insert shifts our positions to the right
				out.getOps().add(TextOpComponent.retain(bo.getText().length()));
				bIndex += bo.getText().length();
				bi++;
				continue;
			}
			if (bo.getType() == TextOpComponent.Type.DELETE) {
				int n = bo.getCount();
				// remote delete reduces our targets; adjust our components over the gap
				shiftOverDelete(out, ao, n);
				advance(aOps, ai, ao, n);
				bi++;
				continue;
			}
		}
		// append remaining of a
		for (int i = ai; i < aOps.size(); i++) out.getOps().add(aOps.get(i));
		return out;
	}

	private void consumeRetain(TextOperation out, TextOpComponent a, int n) {
		if (a.getType() == TextOpComponent.Type.RETAIN) {
			out.getOps().add(TextOpComponent.retain(Math.min(a.getCount(), n)));
		} else if (a.getType() == TextOpComponent.Type.INSERT) {
			out.getOps().add(TextOpComponent.insert(a.getText()));
		} else if (a.getType() == TextOpComponent.Type.DELETE) {
			out.getOps().add(TextOpComponent.delete(Math.min(a.getCount(), n)));
		}
	}

	private void shiftOverDelete(TextOperation out, TextOpComponent a, int n) {
		if (a.getType() == TextOpComponent.Type.RETAIN) {
			out.getOps().add(TextOpComponent.retain(Math.max(0, a.getCount() - n)));
		} else if (a.getType() == TextOpComponent.Type.INSERT) {
			out.getOps().add(TextOpComponent.insert(a.getText()));
		} else if (a.getType() == TextOpComponent.Type.DELETE) {
			out.getOps().add(TextOpComponent.delete(Math.max(0, a.getCount() - n)));
		}
	}

	private String applyOperation(String doc, TextOperation op) {
		StringBuilder out = new StringBuilder();
		int index = 0;
		for (TextOpComponent c : op.getOps()) {
			if (c.getType() == TextOpComponent.Type.RETAIN) {
				out.append(doc, index, Math.min(doc.length(), index + c.getCount()));
				index += c.getCount();
			} else if (c.getType() == TextOpComponent.Type.INSERT) {
				out.append(c.getText());
			} else if (c.getType() == TextOpComponent.Type.DELETE) {
				index += c.getCount();
			}
		}
		if (index < doc.length()) out.append(doc.substring(index));
		return out.toString();
	}
}
