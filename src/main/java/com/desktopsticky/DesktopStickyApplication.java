package com.desktopsticky;
import com.desktopsticky.repository.JsonNoteRepository;
import com.desktopsticky.service.NoteService;
import javafx.application.Application;
import javafx.concurrent.Worker;
import javafx.scene.Scene;
import javafx.scene.paint.Color;
import javafx.scene.web.WebView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.image.PixelWriter;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import netscape.javascript.JSObject;

public final class DesktopStickyApplication extends Application {
    private NoteService service; private boolean maximized;
    private double restoreX, restoreY, restoreW, restoreH;
    @Override public void start(Stage manager) {
        service = new NoteService(new JsonNoteRepository()); WebView web = new WebView();
        web.setContextMenuEnabled(false); web.setStyle("-fx-background-color: transparent;");
        web.getEngine().getLoadWorker().stateProperty().addListener((o,old,state)->{
            if(state==Worker.State.SUCCEEDED){
                ((JSObject)web.getEngine().executeScript("window")).setMember("desktopApp",new DesktopBridge(manager));
                web.getEngine().executeScript("window.dispatchEvent(new Event('desktopBridgeReady'))");
            }
        });
        web.getEngine().load(getClass().getResource("/ui/index.html").toExternalForm());
        manager.initStyle(StageStyle.UNDECORATED); manager.setTitle("Daily Todos"); manager.getIcons().add(createAppIcon());
        DesktopBridge bridge = new DesktopBridge(manager);
        Button close = trafficButton("#ff5d68"); close.setOnAction(e -> bridge.close());
        Button minimize = trafficButton("#ffbd2e"); minimize.setOnAction(e -> bridge.minimize());
        HBox traffic = new HBox(8, close, minimize); traffic.setAlignment(Pos.CENTER_LEFT);
        AnchorPane root = new AnchorPane(web, traffic); AnchorPane.setTopAnchor(web, 0.0); AnchorPane.setRightAnchor(web, 0.0); AnchorPane.setBottomAnchor(web, 0.0); AnchorPane.setLeftAnchor(web, 0.0); AnchorPane.setTopAnchor(traffic, 17.0); AnchorPane.setLeftAnchor(traffic, 14.0);
        final double[] dragOffset = new double[2];
        root.addEventFilter(javafx.scene.input.MouseEvent.MOUSE_PRESSED, e -> { if (e.getY() < 48 && e.getX() > 115) { dragOffset[0] = e.getScreenX() - manager.getX(); dragOffset[1] = e.getScreenY() - manager.getY(); } });
        root.addEventFilter(javafx.scene.input.MouseEvent.MOUSE_DRAGGED, e -> { if (e.getY() < 80 && e.getX() > 115) { manager.setX(e.getScreenX() - dragOffset[0]); manager.setY(e.getScreenY() - dragOffset[1]); } });
        Scene scene=new Scene(root,380,460,Color.web("#fff7c7")); scene.setFill(Color.web("#fff7c7"));
        manager.setScene(scene); manager.show();
    }
    private Button trafficButton(String color) { Button b = new Button(); b.setMinSize(14,14); b.setPrefSize(14,14); b.setMaxSize(14,14); b.setFocusTraversable(false); b.setStyle("-fx-background-color:"+color+";-fx-background-radius:50%;-fx-padding:0;"); return b; }
    private Image createAppIcon() { int n=64; WritableImage image=new WritableImage(n,n); PixelWriter p=image.getPixelWriter(); for(int y=0;y<n;y++) for(int x=0;x<n;x++){ boolean edge=x<4||x>=60||y<4||y>=60; boolean paper=x>=6&&x<58&&y>=6&&y<58; p.setColor(x,y,edge?Color.web("#b98d3d"):paper?Color.web("#fff1a8"):Color.TRANSPARENT); } for(int y=18;y<22;y++) for(int x=16;x<48;x++) p.setColor(x,y,Color.web("#806f3b")); for(int y=28;y<32;y++) for(int x=16;x<43;x++) p.setColor(x,y,Color.web("#806f3b")); for(int y=38;y<42;y++) for(int x=16;x<36;x++) p.setColor(x,y,Color.web("#806f3b")); return image; }
    private final class DesktopBridge { private final Stage stage; private double dx,dy;
        DesktopBridge(Stage s){stage=s;} public void close(){stage.close();} public void minimize(){stage.setIconified(true);}
        public void toggleMaximize(){if(!maximized){restoreX=stage.getX();restoreY=stage.getY();restoreW=stage.getWidth();restoreH=stage.getHeight();var b=Screen.getPrimary().getVisualBounds();stage.setX(b.getMinX());stage.setY(b.getMinY());stage.setWidth(b.getWidth());stage.setHeight(b.getHeight());maximized=true;}else{stage.setX(restoreX);stage.setY(restoreY);stage.setWidth(restoreW);stage.setHeight(restoreH);maximized=false;}}
        public void startDrag(double x,double y){dx=x-stage.getX();dy=y-stage.getY();} public void dragTo(double x,double y){stage.setX(x-dx);stage.setY(y-dy);}
    }
    @Override public void stop(){if(service!=null)service.save();} public static void main(String[] args){launch(args);}
}
