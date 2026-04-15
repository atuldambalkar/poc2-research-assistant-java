package com.poc2.research.queue;

import com.poc2.research.model.AgentTask;
import com.poc2.research.model.TaskStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * In-memory shared task queue that agents pull work from.
 * Replace with Redis / RabbitMQ / SQS for production.
 */
@Component
@Slf4j
public class TaskQueue {

    private final ConcurrentLinkedQueue<AgentTask> queue = new ConcurrentLinkedQueue<>();
    private final List<AgentTask> completed = new ArrayList<>();

    /** Enqueue a new task. */
    public void submit(AgentTask task) {
        task.setStatus(TaskStatus.PENDING);
        queue.add(task);
        log.info("QUEUE ← [{}] {} for '{}'", task.getType(), task.getId(), task.getAssignee());
    }

    /** Claim the next task for a given assignee role. */
    public Optional<AgentTask> claim(String assignee) {
        for (var it = queue.iterator(); it.hasNext(); ) {
            var task = it.next();
            if (task.getAssignee().equals(assignee) && task.getStatus() == TaskStatus.PENDING) {
                task.setStatus(TaskStatus.IN_PROGRESS);
                it.remove();
                log.info("QUEUE → [{}] {} claimed by {}", task.getType(), task.getId(), assignee);
                return Optional.of(task);
            }
        }
        return Optional.empty();
    }

    /** Mark a task as completed and archive it. */
    public void complete(AgentTask task, String output) {
        task.setOutput(output);
        task.setStatus(TaskStatus.COMPLETED);
        task.setCompletedAt(Instant.now());
        completed.add(task);
        log.info("QUEUE ✓ [{}] {} done", task.getType(), task.getId());
    }

    /** Check if there are any pending tasks. */
    public boolean hasPending() {
        return !queue.isEmpty();
    }

    /** Check if there are pending tasks for a specific assignee. */
    public boolean hasPendingFor(String assignee) {
        return queue.stream().anyMatch(t -> t.getAssignee().equals(assignee) && t.getStatus() == TaskStatus.PENDING);
    }

    public List<AgentTask> allCompleted() {
        return List.copyOf(completed);
    }

    public void clear() {
        queue.clear();
        completed.clear();
    }
}
