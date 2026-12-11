import service.ProjectService;
import ui.WorkspaceFrame;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        ProjectService service = new ProjectService();
        SwingUtilities.invokeLater(() -> new WorkspaceFrame(service).setVisible(true));
    }
}