
package ui;

import model.*;
import service.*;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

/*
 * ReviewPanel
 * El panel da mas2ool 3an Review Workflow.
 * By5ally el user ye3mel Submit, Approve, Reject, aw Publish.
 * Kol operation betet3amel through ProjectAccessProxy.
 */

public class ReviewPanel extends JDialog {

    private static final Color BG_DARK = new Color(22, 24, 30);
    private static final Color PANEL_DARK = new Color(32, 35, 44);
    private static final Color CARD_DARK = new Color(43, 47, 59);
    private static final Color PURPLE = new Color(124, 92, 255);
    private static final Color BLUE = new Color(56, 139, 253);
    private static final Color GREEN = new Color(28, 176, 146);
    private static final Color RED = new Color(220, 75, 85);
    private static final Color WHITE = new Color(242, 244, 248);
    private static final Color MUTED = new Color(158, 166, 184);

    private final Project project;
    private final ReviewOperations reviewOperations;
    private final ReviewService reviewService;
    private final Runnable refreshCallback;

    private JLabel statusLabel;
    private JTextArea commentArea;
    private JTextArea historyArea;

    public ReviewPanel(
            JFrame owner,
            Project project,
            ReviewOperations reviewOperations,
            ReviewService reviewService,
            Runnable refreshCallback) {

        super(owner, "Project Review Workflow", true);

        this.project = project;
        this.reviewOperations = reviewOperations;
        this.reviewService = reviewService;
        this.refreshCallback = refreshCallback;

        setSize(650, 550);
        setLocationRelativeTo(owner);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        buildInterface();
        refreshReviewInformation();
    }

    private void buildInterface() {

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(BG_DARK);
        root.setBorder(new EmptyBorder(16, 16, 16, 16));

        // Project information
        JPanel header = new JPanel(new GridLayout(3, 1, 0, 6));
        header.setBackground(PANEL_DARK);
        header.setBorder(new EmptyBorder(14, 14, 14, 14));

        JLabel title = new JLabel(project.getTitle());
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(WHITE);

        JLabel id = new JLabel("Project ID: " + project.getProjectId());
        id.setForeground(MUTED);

        statusLabel = new JLabel();
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        statusLabel.setForeground(GREEN);

        header.add(title);
        header.add(id);
        header.add(statusLabel);

        root.add(header, BorderLayout.NORTH);

        // Center content
        JPanel center = new JPanel(new GridLayout(2, 1, 0, 12));
        center.setOpaque(false);

        // Comment section
        JPanel commentPanel = new JPanel(new BorderLayout(6, 6));
        commentPanel.setBackground(PANEL_DARK);
        commentPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(new Color(60, 65, 80), 1, true),
                        new EmptyBorder(10, 12, 10, 12)
                )
        );

        JLabel commentTitle = new JLabel("Review Comment");
        commentTitle.setForeground(WHITE);
        commentTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));

        commentArea = new JTextArea(3, 30);
        commentArea.setLineWrap(true);
        commentArea.setWrapStyleWord(true);
        commentArea.setBackground(CARD_DARK);
        commentArea.setForeground(WHITE);
        commentArea.setCaretColor(WHITE);
        commentArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JScrollPane commentScroll = new JScrollPane(commentArea);

        commentPanel.add(commentTitle, BorderLayout.NORTH);
        commentPanel.add(commentScroll, BorderLayout.CENTER);

        // History section
        JPanel historyPanel = new JPanel(new BorderLayout(6, 6));
        historyPanel.setBackground(PANEL_DARK);
        historyPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(new Color(60, 65, 80), 1, true),
                        new EmptyBorder(10, 12, 10, 12)
                )
        );

        JLabel historyTitle = new JLabel("Review History");
        historyTitle.setForeground(WHITE);
        historyTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));

        historyArea = new JTextArea();
        historyArea.setEditable(false);
        historyArea.setBackground(CARD_DARK);
        historyArea.setForeground(WHITE);
        historyArea.setFont(new Font("Consolas", Font.PLAIN, 12));

        historyPanel.add(historyTitle, BorderLayout.NORTH);
        historyPanel.add(new JScrollPane(historyArea), BorderLayout.CENTER);

        center.add(commentPanel);
        center.add(historyPanel);

        root.add(center, BorderLayout.CENTER);

        // Action buttons
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
        actions.setBackground(PANEL_DARK);

        JButton submitBtn = createButton("Submit", PURPLE);
        JButton approveBtn = createButton("Approve", GREEN);
        JButton rejectBtn = createButton("Reject", RED);
        JButton publishBtn = createButton("Publish", BLUE);

        submitBtn.addActionListener(e -> performAction("submit"));
        approveBtn.addActionListener(e -> performAction("approve"));
        rejectBtn.addActionListener(e -> performAction("reject"));
        publishBtn.addActionListener(e -> performAction("publish"));

        actions.add(submitBtn);
        actions.add(approveBtn);
        actions.add(rejectBtn);
        actions.add(publishBtn);

        root.add(actions, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    // Execute the selected review operation through the Proxy
    private void performAction(String action) {

        try {

            String projectId = project.getProjectId();
            String comment = commentArea.getText().trim();

            switch (action) {

                case "submit":
                    reviewOperations.submit(projectId);
                    break;

                case "approve":
                    reviewOperations.approve(projectId, comment);
                    break;

                case "reject":
                    reviewOperations.reject(projectId, comment);
                    break;

                case "publish":
                    reviewOperations.publish(projectId);
                    break;

                default:
                    return;
            }

            refreshReviewInformation();

            if (refreshCallback != null) {
                refreshCallback.run();
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Operation completed successfully!\nNew Status: "
                            + project.getStatus(),
                    "Review Workflow",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (SecurityException | IllegalStateException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Operation Not Allowed",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Refresh current status and review history
    private void refreshReviewInformation() {

        statusLabel.setText("Current Status: " + project.getStatus());

        StringBuilder history = new StringBuilder();

        for (ReviewRecord record :
                reviewService.getReviewHistory(project.getProjectId())) {

            history.append("Reviewer ID: ")
                    .append(record.getReviewerId())
                    .append("\n");

            history.append("Status: ")
                    .append(record.getStatus())
                    .append("\n");

            history.append("Comment: ")
                    .append(record.getComment())
                    .append("\n");

            history.append("Date: ")
                    .append(record.getReviewDate())
                    .append("\n");

            history.append("-----------------------------\n");
        }

        if (history.length() == 0) {
            history.append("No review history available yet.");
        }

        historyArea.setText(history.toString());
    }
}
