package com.edwin.BackendToDo.model;

import java.util.Date;
import javax.persistence.Column;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "task")
public class Task {
	
	@Id
	@GeneratedValue
	private int taskId;
    private int userId;
    private String description;
    private boolean isComplete;
    private Date date;
    private Date finishDate;
    // CRDT metadata
    @Column(name = "last_updated_at")
    private Date lastUpdatedAt;
    @Column(name = "last_updated_by")
    private String lastUpdatedBy;
    @Column(name = "version")
    private long version;
    
    public int getTaskId( ) {
    	return taskId;
    }
    public void setTaskId(int newId) {
    	this.taskId = newId;
    }
    public Date getDate() {
        return date;
    }
    public void setDate(Date date) {
        this.date = date;
    }
    public int getId() {
        return userId;
    }
    public void setId(int x) {
        this.userId = x;
    }
    public void setComplete(boolean isComplete) {
        this.isComplete = isComplete;
    }
    public boolean getComplete() {
        return isComplete;
    }
    public String getDescription() {
        return description;
    }
    
    public Date getFinishDate() {
    	return finishDate;
    }

    public void setDescription(String description) {
        this.description = description;
    }
    public Task(int id, String description, Date date, Date finishDate, boolean isComplete) {
        this.userId = id;
        this.description = description;
        this.date = date;
        this.finishDate = finishDate;
        this.isComplete = isComplete;
    }
    
    public Task() {
    	
    }
    
    public Date getLastUpdatedAt() {
    	return lastUpdatedAt;
    }
    public void setLastUpdatedAt(Date lastUpdatedAt) {
    	this.lastUpdatedAt = lastUpdatedAt;
    }
    public String getLastUpdatedBy() {
    	return lastUpdatedBy;
    }
    public void setLastUpdatedBy(String lastUpdatedBy) {
    	this.lastUpdatedBy = lastUpdatedBy;
    }
    public long getVersion() {
    	return version;
    }
    public void setVersion(long version) {
    	this.version = version;
    }
    

}
