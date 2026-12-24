package org.bfg.gui.tabs.file.dialog;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.io.File;

/**
 * Modal dialog for choosing the atlas and metadata files of a bitmap font.
 */
public final class ImportDialog extends JDialog {

    private static final FileNameExtensionFilter IMAGE_FILE_FILTER =
        new FileNameExtensionFilter("Images", ImageIO.getReaderFileSuffixes());
    private static final FileNameExtensionFilter DATA_FILE_FILTER =
        new FileNameExtensionFilter("Data (*.xml)", "xml");

    private final JTextField imageFileField;
    private final JTextField dataFileField;
    private boolean confirmed = false;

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

        this.imageFileField = new JTextField();
        this.dataFileField = new JTextField();

        final JButton imageFileSelectButton = new JButton("...");
        imageFileSelectButton.addActionListener(event -> {
            final String path = showFileChooser("Choose image file", IMAGE_FILE_FILTER);
            if (path == null)
                return;

            this.imageFileField.setText(path);
            suggestDataFile(new File(path));
        });
        addFileRow("Image File", this.imageFileField, imageFileSelectButton);

        add(Box.createVerticalStrut(50));

        final JButton dataFileSelectButton = new JButton("...");
        dataFileSelectButton.addActionListener(event -> {
            final String path = showFileChooser("Choose data file", DATA_FILE_FILTER);
            if (path == null)
                return;

            this.dataFileField.setText(path);
            suggestImageFile(new File(path));
        });
        addFileRow("Data File", this.dataFileField, dataFileSelectButton);

        add(Box.createVerticalStrut(50));

        final JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(event -> {
            this.confirmed = false;
            dispose();
        });
        final JButton importButton = new JButton("Import");
        importButton.addActionListener(event -> {
            this.confirmed = true;
            dispose();
        });
        final JPanel buttons = new JPanel(new BorderLayout());
        buttons.add(cancelButton, BorderLayout.LINE_START);
        buttons.add(Box.createHorizontalStrut(360), BorderLayout.CENTER);
        buttons.add(importButton, BorderLayout.LINE_END);
        add(buttons);

        pack();
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    private void addFileRow(String labelText, JTextField pathField, JButton fileSelectButton) {
        final JLabel label = new JLabel(labelText);
        label.setLabelFor(pathField);
        final JPanel labelContainer = new JPanel(new BorderLayout());
        labelContainer.add(label, BorderLayout.CENTER);
        add(labelContainer);

        final JPanel row = new JPanel(new BorderLayout());
        row.add(pathField, BorderLayout.CENTER);
        row.add(fileSelectButton, BorderLayout.LINE_END);
        add(row);
    }

    private String showFileChooser(String title, FileNameExtensionFilter filter) {
        final JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(filter);
        fileChooser.setAcceptAllFileFilterUsed(false);

        final int action = fileChooser.showDialog(this, title);
        if (action != JFileChooser.APPROVE_OPTION)
            return null;

        return fileChooser.getSelectedFile().getAbsolutePath();
    }

    private void suggestDataFile(File imageFile) {
        if (!this.dataFileField.getText().isBlank())
            return;

        final File directory = imageFile.getParentFile();
        final String name = imageFile.getName();
        File dataFile = new File(directory, withoutExtension(name) + ".xml");
        if (!dataFile.isFile())
            dataFile = new File(directory, name + ".xml");

        if (dataFile.isFile())
            this.dataFileField.setText(dataFile.getAbsolutePath());
    }

    private void suggestImageFile(File dataFile) {
        if (!this.imageFileField.getText().isBlank() || !dataFile.isFile() || !DATA_FILE_FILTER.accept(dataFile))
            return;

        final File directory = dataFile.getParentFile();
        final String stem = withoutExtension(dataFile.getName());
        final File exactImage = new File(directory, stem);
        if (exactImage.isFile() && IMAGE_FILE_FILTER.accept(exactImage)) {
            this.imageFileField.setText(exactImage.getAbsolutePath());
            return;
        }

        final File[] files = directory.listFiles();
        if (files == null)
            return;

        File match = null;
        for (File file : files) {
            if (!file.isFile() || !IMAGE_FILE_FILTER.accept(file) || !withoutExtension(file.getName()).equals(stem))
                continue;

            if (match != null)
                return;

            match = file;
        }

        if (match != null)
            this.imageFileField.setText(match.getAbsolutePath());
    }

    private static String withoutExtension(String name) {
        final int extensionIndex = name.lastIndexOf('.');
        if (extensionIndex > 0)
            return name.substring(0, extensionIndex);

        return name;
    }

    /**
     * Returns the file selection and confirmation state after the dialog closes.
     *
     * @return The resulting import configuration.
     */
    public ImportDialogResult getResult() {
        return new ImportDialogResult(
            this.confirmed, new File(this.imageFileField.getText()), new File(this.dataFileField.getText()));
    }

    /**
     * Contains the file selection and confirmation state of an {@link ImportDialog}.
     */
    public static final class ImportDialogResult {

        /** {@code true} if the user confirmed the import. */
        public final boolean confirmed;

        /** Path to the atlas image file. */
        public final File imageFile;

        /** Path to the XML file containing the font metadata. */
        public final File dataFile;

        private ImportDialogResult(boolean confirmed, File imageFile, File dataFile) {
            this.confirmed = confirmed;
            this.imageFile = imageFile;
            this.dataFile = dataFile;
        }
    }
}
