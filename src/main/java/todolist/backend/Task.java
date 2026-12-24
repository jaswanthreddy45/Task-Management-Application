package todolist.backend;

import java.io.Serializable;
import java.util.Date;

public class Task implements Serializable {
    private String title;
    private String priority;
    private String category;
    private Date dueDate;
    private String description;
    private boolean complete;
    private int progress;

    public Task(String title, String priority, String category, Date dueDate, String description) {
        this.title = title;
        this.priority = priority;
        this.category = category;
        this.dueDate = dueDate;
        this.description = description;
        this.complete = false;
        this.progress = 0;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public Date getDueDate() { return dueDate; }
    public void setDueDate(Date dueDate) { this.dueDate = dueDate; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public boolean isComplete() { return complete; }
    public void setComplete(boolean complete) { this.complete = complete; }

    public int getProgress() { return progress; }
    public void setProgress(int progress) { 
        this.progress = Math.min(100, Math.max(0, progress));
        this.complete = (progress == 100);
    }
} 