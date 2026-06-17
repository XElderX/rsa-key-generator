package com.keygenerator.app;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;

/**
 * Small offline desktop utility for generating RSA key pairs.
 * Public keys are exported as X.509 PEM and private keys as PKCS#8 PEM.
 */
public final class RsaKeyGeneratorApp extends JFrame {
    private static final String APP_TITLE = "RSA Key Generator";
    private static final String RSA = "RSA";
    private static final DateTimeFormatter FILE_TIMESTAMP =
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private final JComboBox<Integer> keySizeBox = new JComboBox<>(new Integer[]{2048, 3072, 4096});
    private final JTextArea publicKeyArea = createTextArea();
    private final JTextArea privateKeyArea = createTextArea();
    private final JButton generateButton = new JButton("Generate key pair");
    private final JButton saveButton = new JButton("Save both PEM files");
    private final JButton copyPublicButton = new JButton("Copy public key");
    private final JButton copyPrivateButton = new JButton("Copy private key");
    private final JButton clearButton = new JButton("Clear");
    private final JLabel statusLabel = new JLabel("Ready. Keys are generated locally on this computer.");

    private String publicKeyPem = "";
    private String privateKeyPem = "";

    public RsaKeyGeneratorApp() {
        super(APP_TITLE);
        configureWindow();
        buildUi();
        bindActions();
        updateActionState(false);
    }

    private void configureWindow() {
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(920, 650));
        setSize(1080, 760);
        setLocationRelativeTo(null);
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(new EmptyBorder(16, 16, 16, 16));
        setContentPane(root);

        JPanel header = new JPanel(new BorderLayout(12, 8));
        JLabel title = new JLabel(APP_TITLE);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        JLabel subtitle = new JLabel(
                "Generate RSA public/private keys offline. Public: X.509 PEM. Private: PKCS#8 PEM."
        );
        subtitle.setForeground(UIManager.getColor("Label.disabledForeground"));

        JPanel titleBlock = new JPanel();
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        titleBlock.add(title);
        titleBlock.add(Box.createVerticalStrut(3));
        titleBlock.add(subtitle);
        header.add(titleBlock, BorderLayout.CENTER);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controls.add(new JLabel("RSA size:"));
        keySizeBox.setSelectedItem(2048);
        controls.add(keySizeBox);
        generateButton.setFont(generateButton.getFont().deriveFont(Font.BOLD));
        controls.add(generateButton);
        header.add(controls, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Public key", createKeyPanel(
                publicKeyArea,
                copyPublicButton,
                "Safe to share with systems that need to verify signatures or encrypt data for you."
        ));
        tabs.addTab("Private key", createKeyPanel(
                privateKeyArea,
                copyPrivateButton,
                "Secret: anyone with this key may impersonate you. Store it securely and never send it casually."
        ));
        root.add(tabs, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(12, 0));
        statusLabel.setBorder(new EmptyBorder(4, 2, 4, 2));
        footer.add(statusLabel, BorderLayout.CENTER);

        JPanel footerButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footerButtons.add(clearButton);
        footerButtons.add(saveButton);
        footer.add(footerButtons, BorderLayout.EAST);
        root.add(footer, BorderLayout.SOUTH);
    }

    private JPanel createKeyPanel(JTextArea area, JButton copyButton, String hint) {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel hintLabel = new JLabel("<html>" + escapeHtml(hint) + "</html>");
        panel.add(hintLabel, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(area);
        scrollPane.setBorder(BorderFactory.createEtchedBorder());
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actions.add(copyButton);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private void bindActions() {
        generateButton.addActionListener(event -> generateKeys());
        copyPublicButton.addActionListener(event -> copyToClipboard(publicKeyPem, "Public key copied."));
        copyPrivateButton.addActionListener(event -> copyPrivateKey());
        saveButton.addActionListener(event -> chooseAndSaveKeys());
        clearButton.addActionListener(event -> clearKeys());
    }

    private void generateKeys() {
        Integer selectedSize = (Integer) keySizeBox.getSelectedItem();
        int keySize = selectedSize == null ? 2048 : selectedSize;

        updateBusyState(true);
        statusLabel.setText("Generating a " + keySize + "-bit RSA key pair…");

        SwingWorker<KeyPair, Void> worker = new SwingWorker<>() {
            @Override
            protected KeyPair doInBackground() throws NoSuchAlgorithmException {
                KeyPairGenerator generator = KeyPairGenerator.getInstance(RSA);
                generator.initialize(keySize, new SecureRandom());
                return generator.generateKeyPair();
            }

            @Override
            protected void done() {
                try {
                    KeyPair pair = get();
                    publicKeyPem = toPem("PUBLIC KEY", pair.getPublic().getEncoded());
                    privateKeyPem = toPem("PRIVATE KEY", pair.getPrivate().getEncoded());
                    publicKeyArea.setText(publicKeyPem);
                    privateKeyArea.setText(privateKeyPem);
                    publicKeyArea.setCaretPosition(0);
                    privateKeyArea.setCaretPosition(0);
                    updateActionState(true);
                    statusLabel.setText(keySize + "-bit RSA key pair generated successfully.");
                } catch (Exception exception) {
                    showError("Key generation failed", rootCauseMessage(exception));
                    statusLabel.setText("Key generation failed.");
                } finally {
                    updateBusyState(false);
                }
            }
        };
        worker.execute();
    }

    private void copyPrivateKey() {
        if (privateKeyPem.isBlank()) {
            return;
        }

        int answer = JOptionPane.showConfirmDialog(
                this,
                "The private key is secret. Copy it to the clipboard?",
                "Copy private key",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (answer == JOptionPane.YES_OPTION) {
            copyToClipboard(privateKeyPem, "Private key copied. Clear the clipboard after use.");
        }
    }

    private void chooseAndSaveKeys() {
        if (publicKeyPem.isBlank() || privateKeyPem.isBlank()) {
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Choose a folder for the PEM files");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setAcceptAllFileFilterUsed(false);

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path folder = chooser.getSelectedFile().toPath();
        String stamp = LocalDateTime.now().format(FILE_TIMESTAMP);
        Path publicPath = folder.resolve("rsa-public-" + stamp + ".pem");
        Path privatePath = folder.resolve("rsa-private-" + stamp + ".pem");

        try {
            Files.createDirectories(folder);
            Files.writeString(publicPath, publicKeyPem, StandardCharsets.US_ASCII);
            Files.writeString(privatePath, privateKeyPem, StandardCharsets.US_ASCII);
            restrictPrivateKeyPermissions(privatePath);

            statusLabel.setText("Saved: " + publicPath.getFileName() + " and " + privatePath.getFileName());
            JOptionPane.showMessageDialog(
                    this,
                    "Keys saved successfully:\n\n" + publicPath + "\n" + privatePath
                            + "\n\nKeep the private key secure.",
                    "Keys saved",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IOException exception) {
            showError("Could not save keys", exception.getMessage());
        }
    }

    private static void restrictPrivateKeyPermissions(Path privatePath) {
        try {
            Files.setPosixFilePermissions(privatePath, java.util.Set.of(
                    java.nio.file.attribute.PosixFilePermission.OWNER_READ,
                    java.nio.file.attribute.PosixFilePermission.OWNER_WRITE
            ));
        } catch (UnsupportedOperationException | IOException ignored) {
            // Non-POSIX filesystems (for example Windows) do not support these permissions.
        }
    }

    private void clearKeys() {
        if (publicKeyPem.isBlank() && privateKeyPem.isBlank()) {
            return;
        }

        int answer = JOptionPane.showConfirmDialog(
                this,
                "Clear the generated keys from the application?",
                "Clear keys",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (answer == JOptionPane.YES_OPTION) {
            publicKeyPem = "";
            privateKeyPem = "";
            publicKeyArea.setText("");
            privateKeyArea.setText("");
            updateActionState(false);
            statusLabel.setText("Keys cleared.");
        }
    }

    private void copyToClipboard(String text, String successMessage) {
        if (text == null || text.isBlank()) {
            return;
        }
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text), null);
        statusLabel.setText(successMessage);
    }

    private void updateBusyState(boolean busy) {
        generateButton.setEnabled(!busy);
        keySizeBox.setEnabled(!busy);
        setCursor(Cursor.getPredefinedCursor(busy ? Cursor.WAIT_CURSOR : Cursor.DEFAULT_CURSOR));
    }

    private void updateActionState(boolean hasKeys) {
        copyPublicButton.setEnabled(hasKeys);
        copyPrivateButton.setEnabled(hasKeys);
        saveButton.setEnabled(hasKeys);
        clearButton.setEnabled(hasKeys);
    }

    private void showError(String title, String message) {
        JOptionPane.showMessageDialog(
                this,
                message == null || message.isBlank() ? "An unknown error occurred." : message,
                title,
                JOptionPane.ERROR_MESSAGE
        );
    }

    private static JTextArea createTextArea() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setMargin(new Insets(10, 10, 10, 10));
        return area;
    }

    private static String toPem(String type, byte[] encoded) {
        String base64 = Base64.getMimeEncoder(64, new byte[]{'\n'}).encodeToString(encoded);
        return "-----BEGIN " + type + "-----\n"
                + base64
                + "\n-----END " + type + "-----\n";
    }

    private static String rootCauseMessage(Throwable throwable) {
        Throwable current = throwable;
        while (current.getCause() != null) {
            current = current.getCause();
        }
        return current.getMessage() == null ? current.getClass().getSimpleName() : current.getMessage();
    }

    private static String escapeHtml(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private static void installSystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException ignored) {
            // Swing's default look and feel remains available.
        }
    }

    public static void main(String[] args) {
        installSystemLookAndFeel();
        SwingUtilities.invokeLater(() -> new RsaKeyGeneratorApp().setVisible(true));
    }
}
