import Controller.FireController;
import Model.FireModel;
import View.FireView;
import javax.swing.*;

public class FireAnimation {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FireModel model = new FireModel(280, 140);
            FireView view = new FireView(model);
            FireController controller = new FireController(model, view);

            JFrame frame = new JFrame("Fuego Realista - Mayor Anchura y Temperatura");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(view);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

            controller.startAnimation();
        });
    }
}