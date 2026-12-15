package ui;

import model.ExportJob;
import model.JobStatus;
import model.Project;
import pattern.singleton.*;
import pattern.prototype.*;
import pattern.factory.*;
import pattern.adapter.*;
import pattern.decorator.*;
import pattern.proxy.*;
import pattern.strategy.*;
import service.ExportService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ExportPanel extends JDialog {

    private final Project project;
    private final ExportService exportService;
    private final Runnable onUpdate;

    private JComboBox<String> presetCombo;
    private DefaultTableModel tableModel;

    public ExportPanel(Frame owner, Project project, ExportService exportService, Runnable onUpdate) {
        super(owner, "Export Project - " + project.getTitle(), true);
        this.project = project;
        this.exportService = exportService;
        this.onUpdate = onUpdate;

        setSize(780, 420);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));

        initUI();
        loadJobs();
    }

    private void initUI() {
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topPanel.add(new JLabel("Export Preset:"));

        presetCombo = new JComboBox<>(new String[]{
                "Social Media (1080x1920 MP4)",
                "Web Streaming (1920x1080 MP4/WebM)",
                "Master Archive (4K Lossless ZIP)"
        });
        topPanel.add(presetCombo);

        JButton exportBtn = new JButton("Run Export");
        exportBtn.addActionListener(e -> runSelectedExport());
        topPanel.add(exportBtn);

        add(topPanel, BorderLayout.NORTH);

        String[] columns = {"Job ID", "Preset", "Status", "Progress", "Output / Error", "Created At"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable jobsTable = new JTable(tableModel);
        jobsTable.setRowHeight(24);
        add(new JScrollPane(jobsTable), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dispose());
        bottomPanel.add(closeBtn);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void runSelectedExport() {
        int index = presetCombo.getSelectedIndex();
        ExportStrategy selectedStrategy;

        if (index == 0) {
            selectedStrategy = new SocialExportStrategy();
        } else if (index == 1) {
            selectedStrategy = new WebExportStrategy();
        } else {
            selectedStrategy = new ArchiveExportStrategy();
        }

        exportService.setStrategy(selectedStrategy);
        ExportJob job = exportService.exportProject(project);

        loadJobs();
        if (onUpdate != null) {
            onUpdate.run();
        }

        if (job.getStatus() == JobStatus.COMPLETED) {
            JOptionPane.showMessageDialog(this, "Export Completed!\n" + job.getOutputSummary());
        } else {
            JOptionPane.showMessageDialog(this, "Export Failed: " + job.getErrorMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadJobs() {
        tableModel.setRowCount(0);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        List<ExportJob> jobs = exportService.getJobsForProject(project.getProjectId());

        for (ExportJob job : jobs) {
            String details = (job.getStatus() == JobStatus.FAILED)
                    ? "ERROR: " + job.getErrorMessage()
                    : job.getOutputSummary();

            tableModel.addRow(new Object[]{
                    job.getJobId(),
                    job.getExportType(),
                    job.getStatus(),
                    job.getProgress() + "%",
                    details,
                    job.getCreatedAt().format(fmt)
            });
        }
    }
}