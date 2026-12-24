package org.bfg.gui.tabs.file.dialog;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;

/**
 * Modal dialog for choosing the atlas and metadata files of a bitmap font.
 */
public final class ImportDialog extends JDialog {

    /**
     * Creates an instance of this modal dialog centered on the {@code parent}.
     *
     * @param parent The owner {@link JFrame}.
     * @param title  The title of the dialog.
     */
    public ImportDialog(JFrame parent, String title) {
        super(parent, title, true);
        setLayout(new BoxLayout(getContentPane(), BoxLayout.PAGE_AXIS));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        addFileRow("Image File", "Choose image file", "png", "Image (*.png)");

        add(Box.createVerticalStrut(50));

        addFileRow("Data File", "Choose data file", "xml", "Data (*.xml)");

        add(Box.createVerticalStrut(50));

        final JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(event -> dispose());
        final JPanel buttons = new JPanel(new BorderLayout());
        buttons.add(cancelButton, BorderLayout.LINE_START);
        buttons.add(Box.createHorizontalStrut(360), BorderLayout.CENTER);
        add(buttons);

        pack();
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    private void addFileRow(String labelText, String title, String extension, String description) {
        final JTextField pathField = new JTextField();
        final JLabel label = new JLabel(labelText);
        label.setLabelFor(pathField);
        final JPanel labelContainer = new JPanel(new BorderLayout());
        labelContainer.add(label, BorderLayout.CENTER);
        add(labelContainer);

        final JButton fileSelectButton = new JButton("...");
        fileSelectButton.addActionListener(event -> {
            final String path = showFileChooser(title, extension, description);
            if (path != null)
                pathField.setText(path);
        });

        final JPanel row = new JPanel(new BorderLayout());
        row.add(pathField, BorderLayout.CENTER);
        row.add(fileSelectButton, BorderLayout.LINE_END);
        add(row);
    }

    private String showFileChooser(String title, String extension, String description) {
        final JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter(description, extension));
        fileChooser.setAcceptAllFileFilterUsed(false);

        final int action = fileChooser.showDialog(this, title);
        if (action != JFileChooser.APPROVE_OPTION)
            return null;

        return fileChooser.getSelectedFile().getAbsolutePath();
    }
}
