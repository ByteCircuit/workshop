package com.app.controller;

import com.app.model.Task;
import com.app.service.SupabaseService;
import com.app.util.SceneManager;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

public class DashboardController {

    @FXML private ListView<Task>  taskList;
    @FXML private TextField       titleField;
    @FXML private TextArea        descField;
    @FXML private Button          addBtn;
    @FXML private Button          deleteBtn;
    @FXML private Button          toggleBtn;
    @FXML private Label           statusLabel;
    @FXML private Label           taskCountLabel;

    private final ObservableList<Task> tasks = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        taskList.setItems(tasks);
        taskList.setCellFactory(lv -> new TaskCell());
        taskList.getSelectionModel().selectedItemProperty()
                .addListener((obs, old, sel) -> updateButtonState(sel));

        deleteBtn.setDisable(true);
        toggleBtn.setDisable(true);

        loadTasks();
    }

    // ── Load ───────────────────────────────────────────

    private void loadTasks() {
        setStatus("Loading tasks…");
        new Thread(() -> {
            try {
                List<Task> fetched = SupabaseService.getInstance().fetchTasks();
                Platform.runLater(() -> {
                    tasks.setAll(fetched);
                    taskCountLabel.setText(fetched.size() + " task(s)");
                    setStatus("Ready");
                });
            } catch (Exception e) {
                Platform.runLater(() -> setStatus("Error: " + e.getMessage()));
            }
        }).start();
    }

    // ── Add ────────────────────────────────────────────

    @FXML
    private void handleAdd() {
        String title = titleField.getText().trim();
        if (title.isEmpty()) { setStatus("Title is required."); return; }

        Task t = new Task(title, descField.getText().trim());
        addBtn.setDisable(true);
        setStatus("Adding task…");

        new Thread(() -> {
            try {
                Task created = SupabaseService.getInstance().createTask(t);
                Platform.runLater(() -> {
                    tasks.add(0, created);
                    taskCountLabel.setText(tasks.size() + " task(s)");
                    titleField.clear();
                    descField.clear();
                    setStatus("Task added.");
                    addBtn.setDisable(false);
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    setStatus("Error: " + e.getMessage());
                    addBtn.setDisable(false);
                });
            }
        }).start();
    }

    // ── Toggle complete ────────────────────────────────

    @FXML
    private void handleToggle() {
        Task sel = taskList.getSelectionModel().getSelectedItem();
        if (sel == null) return;

        boolean newState = !sel.isCompleted();
        setStatus("Updating…");

        new Thread(() -> {
            try {
                SupabaseService.getInstance().updateCompleted(sel.getId(), newState);
                Platform.runLater(() -> {
                    sel.setCompleted(newState);
                    taskList.refresh();
                    toggleBtn.setText(newState ? "Mark Pending" : "Mark Done");
                    setStatus(newState ? "Marked as done." : "Marked as pending.");
                });
            } catch (Exception e) {
                Platform.runLater(() -> setStatus("Error: " + e.getMessage()));
            }
        }).start();
    }

    // ── Delete ─────────────────────────────────────────

    @FXML
    private void handleDelete() {
        Task sel = taskList.getSelectionModel().getSelectedItem();
        if (sel == null) return;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete \"" + sel.getTitle() + "\"?", ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText(null);
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                new Thread(() -> {
                    try {
                        SupabaseService.getInstance().deleteTask(sel.getId());
                        Platform.runLater(() -> {
                            tasks.remove(sel);
                            taskCountLabel.setText(tasks.size() + " task(s)");
                            setStatus("Task deleted.");
                        });
                    } catch (Exception e) {
                        Platform.runLater(() -> setStatus("Error: " + e.getMessage()));
                    }
                }).start();
            }
        });
    }

    // ── Logout ─────────────────────────────────────────

    @FXML
    private void handleLogout() {
        SupabaseService.getInstance().signOut();
        SceneManager.switchTo("login");
    }

    // ── Helpers ────────────────────────────────────────

    private void updateButtonState(Task sel) {
        boolean has = sel != null;
        deleteBtn.setDisable(!has);
        toggleBtn.setDisable(!has);
        if (has) toggleBtn.setText(sel.isCompleted() ? "Mark Pending" : "Mark Done");
    }

    private void setStatus(String msg) {
        statusLabel.setText(msg);
    }

    // ── Custom ListCell ────────────────────────────────

    private static class TaskCell extends ListCell<Task> {
        @Override
        protected void updateItem(Task task, boolean empty) {
            super.updateItem(task, empty);
            if (empty || task == null) {
                setText(null);
                setGraphic(null);
                getStyleClass().removeAll("task-done", "task-pending");
                return;
            }

            Label titleLbl = new Label(task.getTitle());
            titleLbl.getStyleClass().add("task-title");

            Label descLbl = new Label(
                task.getDescription() != null && !task.getDescription().isBlank()
                    ? task.getDescription() : "(no description)"
            );
            descLbl.getStyleClass().add("task-desc");

            Label statusBadge = new Label(task.isCompleted() ? "✓ Done" : "● Pending");
            statusBadge.getStyleClass().add(task.isCompleted() ? "badge-done" : "badge-pending");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            HBox row = new HBox(10, titleLbl, spacer, statusBadge);
            VBox box = new VBox(3, row, descLbl);
            box.getStyleClass().add("task-cell-box");

            setGraphic(box);
            setText(null);
            getStyleClass().removeAll("task-done", "task-pending");
            getStyleClass().add(task.isCompleted() ? "task-done" : "task-pending");
        }
    }
}
