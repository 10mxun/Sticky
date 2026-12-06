package com.desktopsticky;

import com.desktopsticky.model.NoteColor;
import com.desktopsticky.model.StickyNote;
import com.desktopsticky.model.Task;
import com.desktopsticky.repository.JsonNoteRepository;
import com.desktopsticky.service.NoteService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.concurrent.Worker;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.geometry.Pos;
import javafx.scene.paint.Color;
import javafx.scene.web.WebView;
import javafx.scene.control.Button;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;
import netscape.javascript.JSObject;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class DesktopStickyApplication extends Application {
    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    private NoteService service;
    private StickyNote note;
    private Stage manager;

    @Override
    public void start(Stage stage) {
        manager = stage;
        service = new NoteService(new JsonNoteRepository());
        note = service.primaryNote();

        WebView web = new WebView();
        web.setContextMenuEnabled(false);
        web.setStyle("-fx-background-color: transparent;");
        DesktopBridge bridge = new DesktopBridge();
        web.getEngine().getLoadWorker().stateProperty().addListener((o, old, state) -> {
            if (state == Worker.State.SUCCEEDED) {
                ((JSObject) web.getEngine().executeScript("window")).setMember("desktopApp", bridge);
                web.getEngine().executeScript("window.dispatchEvent(new Event('desktopBridgeReady'))");
            }
        });
        web.getEngine().load(getClass().getResource("/ui/index.html").toExternalForm());

        manager.initStyle(StageStyle.UNDECORATED);
        manager.setTitle("Daily Todos");
        manager.getIcons().add(createAppIcon());
        Button close = trafficButton("#ff5d68");
        close.setOnAction(e -> manager.close());
        Button minimize = trafficButton("#ffbd2e");
        minimize.setOnAction(e -> manager.setIconified(true));
        HBox traffic = new HBox(8, close, minimize);
        traffic.setAlignment(Pos.CENTER_LEFT);

        AnchorPane root = new AnchorPane(web, traffic);
        AnchorPane.setTopAnchor(web, 0.0);
        AnchorPane.setRightAnchor(web, 0.0);
        AnchorPane.setBottomAnchor(web, 0.0);
        AnchorPane.setLeftAnchor(web, 0.0);
        AnchorPane.setTopAnchor(traffic, 17.0);
        AnchorPane.setLeftAnchor(traffic, 14.0);
        Scene scene = new Scene(root, note.width, note.height, Color.web(note.color.hex));
        manager.setScene(scene);
        manager.setAlwaysOnTop(note.alwaysOnTop);
        restoreWindowBounds();
        manager.show();
        trackWindowBounds();
    }

    private void restoreWindowBounds() {
        List<Screen> screens = Screen.getScreensForRectangle(note.x, note.y, note.width, note.height);
        Rectangle2D bounds = (screens.isEmpty() ? Screen.getPrimary() : screens.get(0)).getVisualBounds();
        double width = Math.min(Math.max(300, note.width), bounds.getWidth());
        double height = Math.min(Math.max(340, note.height), bounds.getHeight());
        manager.setWidth(width);
        manager.setHeight(height);
        manager.setX(Math.max(bounds.getMinX(), Math.min(note.x, bounds.getMaxX() - width)));
        manager.setY(Math.max(bounds.getMinY(), Math.min(note.y, bounds.getMaxY() - height)));
    }

    private void trackWindowBounds() {
        PauseTransition saveDelay = new PauseTransition(Duration.millis(350));
        saveDelay.setOnFinished(e -> saveWindowBounds());
        manager.xProperty().addListener((o, old, value) -> saveDelay.playFromStart());
        manager.yProperty().addListener((o, old, value) -> saveDelay.playFromStart());
        manager.widthProperty().addListener((o, old, value) -> saveDelay.playFromStart());
        manager.heightProperty().addListener((o, old, value) -> saveDelay.playFromStart());
        manager.setOnHidden(e -> saveWindowBounds());
    }

    private void saveWindowBounds() {
        if (manager == null || !manager.isShowing()) return;
        note.x = manager.getX();
        note.y = manager.getY();
        note.width = manager.getWidth();
        note.height = manager.getHeight();
        service.save();
    }

    private Button trafficButton(String color) {
        Button button = new Button();
        button.setMinSize(14, 14);
        button.setPrefSize(14, 14);
        button.setMaxSize(14, 14);
        button.setFocusTraversable(false);
        button.setStyle("-fx-background-color:" + color + ";-fx-background-radius:50%;-fx-padding:0;");
        return button;
    }

    private Image createAppIcon() {
        int n = 64;
        WritableImage image = new WritableImage(n, n);
        PixelWriter pixels = image.getPixelWriter();
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                boolean edge = x < 4 || x >= 60 || y < 4 || y >= 60;
                pixels.setColor(x, y, edge ? Color.web("#b98d3d") : Color.web("#fff1a8"));
            }
        }
        for (int y = 18; y < 22; y++) for (int x = 16; x < 48; x++) pixels.setColor(x, y, Color.web("#806f3b"));
        for (int y = 28; y < 32; y++) for (int x = 16; x < 43; x++) pixels.setColor(x, y, Color.web("#806f3b"));
        for (int y = 38; y < 42; y++) for (int x = 16; x < 36; x++) pixels.setColor(x, y, Color.web("#806f3b"));
        return image;
    }

    private final class DesktopBridge {
        private double dragOffsetX;
        private double dragOffsetY;
        public void close() { manager.close(); }
        public void minimize() { manager.setIconified(true); }
        public void startDrag(double screenX, double screenY) {
            dragOffsetX = screenX - manager.getX();
            dragOffsetY = screenY - manager.getY();
        }
        public void dragTo(double screenX, double screenY) {
            manager.setX(screenX - dragOffsetX);
            manager.setY(screenY - dragOffsetY);
        }

        public String loadState() {
            try {
                return mapper.writeValueAsString(stateJson());
            } catch (Exception e) {
                throw new IllegalStateException("노트 데이터를 읽지 못했습니다.", e);
            }
        }

        public String saveState(String json) {
            try {
                JsonNode root = mapper.readTree(json);
                Map<String, Task> existing = new HashMap<>();
                for (Task task : note.tasks) existing.put(task.id, task);
                List<Task> updated = new ArrayList<>();
                JsonNode groups = root.path("groups");
                if (groups.isArray()) {
                    for (JsonNode group : groups) {
                        String date = group.path("date").asText("오늘");
                        JsonNode items = group.path("items");
                        if (!items.isArray()) continue;
                        for (JsonNode item : items) {
                            String content = item.path("content").asText("").trim();
                            if (content.isEmpty()) continue;
                            String id = item.path("id").asText("");
                            Task task = existing.remove(id);
                            if (task == null) {
                                task = new Task(content);
                                if (!id.isBlank()) task.id = id;
                            }
                            boolean completed = item.path("completed").asBoolean(false);
                            if (!task.content.equals(content) || task.completed != completed) task.updatedAt = LocalDateTime.now();
                            task.content = content;
                            task.completed = completed;
                            task.groupDate = date.isBlank() ? "오늘" : date;
                            if (task.createdAt == null) task.createdAt = LocalDateTime.now();
                            if (task.updatedAt == null) task.updatedAt = task.createdAt;
                            updated.add(task);
                        }
                    }
                }
                note.tasks.clear();
                note.tasks.addAll(updated);
                note.taskListInitialized = true;
                String color = root.path("color").asText(note.color.name());
                try { note.color = NoteColor.valueOf(color); } catch (IllegalArgumentException ignored) { }
                service.save();
                return loadState();
            } catch (Exception e) {
                throw new IllegalArgumentException("노트 데이터를 저장하지 못했습니다.", e);
            }
        }

        private ObjectNode stateJson() {
            ObjectNode root = mapper.createObjectNode();
            root.put("color", note.color.name());
            root.put("taskListInitialized", note.taskListInitialized);
            ArrayNode groups = root.putArray("groups");
            Map<String, ArrayNode> byDate = new LinkedHashMap<>();
            for (Task task : note.tasks) {
                String date = task.groupDate == null || task.groupDate.isBlank() ? "오늘" : task.groupDate;
                ArrayNode items = byDate.get(date);
                if (items == null) {
                    ObjectNode group = groups.addObject();
                    group.put("date", date);
                    items = group.putArray("items");
                    byDate.put(date, items);
                }
                ObjectNode item = items.addObject();
                item.put("id", task.id);
                item.put("content", task.content);
                item.put("completed", task.completed);
                if (task.createdAt != null) item.put("createdAt", task.createdAt.toString());
                if (task.updatedAt != null) item.put("updatedAt", task.updatedAt.toString());
            }
            if (groups.isEmpty()) {
                ObjectNode today = groups.addObject();
                today.put("date", "오늘");
                today.putArray("items");
            }
            return root;
        }
    }

    @Override
    public void stop() {
        if (service != null) {
            if (manager != null) {
                note.x = manager.getX();
                note.y = manager.getY();
                note.width = manager.getWidth();
                note.height = manager.getHeight();
            }
            service.save();
        }
    }

    public static void main(String[] args) { launch(args); }
}
