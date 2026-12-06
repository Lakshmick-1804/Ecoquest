package ui;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * Screen 3 - player registration.
 */
public class RegistrationScreen extends BaseScreen {

    private EcoTextField nameField;
    private JLabel validationLabel;

    public RegistrationScreen(ScreenHost host) {
        super(host);
    }

    @Override
    protected void build() {
        JPanel page = new JPanel(new GridBagLayout());
        page.setOpaque(false);
        page.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));

        GridBagConstraints artConstraints = new GridBagConstraints();
        artConstraints.gridx = 0;
        artConstraints.gridy = 0;
        artConstraints.weightx = 0.48;
        artConstraints.weighty = 1.0;
        artConstraints.fill = GridBagConstraints.BOTH;
        artConstraints.insets = new Insets(0, 0, 0, 18);
        page.add(buildArtPanel(), artConstraints);

        GridBagConstraints formConstraints = new GridBagConstraints();
        formConstraints.gridx = 1;
        formConstraints.gridy = 0;
        formConstraints.weightx = 0.52;
        formConstraints.weighty = 1.0;
        formConstraints.fill = GridBagConstraints.BOTH;
        page.add(buildFormPanel(), formConstraints);

        add(page, BorderLayout.CENTER);
        SwingUtilities.invokeLater(() -> {
            if (nameField != null) {
                nameField.requestFocusInWindow();
            }
        });
    }

    private JPanel buildArtPanel() {
        EcoArt art = new EcoArt(EcoArt.Scene.WELCOME, 28);
        art.setLayout(new BorderLayout());
        art.setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        top.setOpaque(false);
        top.add(new PillLabel("NEW EXPLORER", new Color(255, 255, 255, 220),
                UiTheme.FOREST_900));
        art.add(top, BorderLayout.NORTH);

        RoundedPanel overlay = new RoundedPanel(new Color(9, 43, 27, 200),
                UiTheme.RADIUS_LARGE, false);
        overlay.setBorder(BorderFactory.createEmptyBorder(24, 26, 24, 26));
        overlay.setLayout(new BoxLayout(overlay, BoxLayout.Y_AXIS));

        JLabel title = UiComponents.label("Every journey starts with a name.",
                UiTheme.H1, UiTheme.WHITE);
        title.setAlignmentX(LEFT_ALIGNMENT);
        overlay.add(title);
        overlay.add(UiComponents.spacer(0, 8));

        JTextArea text = UiComponents.body(
                "Your Eco Ranger profile keeps every mission, eco-point, unlocked level "
                        + "and achievement together in one save file.",
                UiTheme.BODY, new Color(0xD9EEDF));
        text.setAlignmentX(LEFT_ALIGNMENT);
        text.setMaximumSize(new Dimension(420, 78));
        overlay.add(text);
        overlay.add(UiComponents.spacer(0, 17));

        overlay.add(featureLine("65%", "of plastic pollution can be prevented by reuse and recycling."));
        overlay.add(UiComponents.spacer(0, 10));
        overlay.add(featureLine("1.2M", "trees are lost every day to deforestation worldwide."));
        overlay.add(UiComponents.spacer(0, 10));
        overlay.add(featureLine("2B", "people already live in areas facing water scarcity."));

        JPanel south = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        south.setOpaque(false);
        south.add(overlay);
        art.add(south, BorderLayout.SOUTH);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(art, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel featureLine(String value, String text) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 0));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.add(new PillLabel(value, new Color(255, 255, 255, 32), UiTheme.LIME));
        row.add(UiComponents.label(text, UiTheme.TINY, new Color(0xD9EEDF)));
        return row;
    }

    private JPanel buildFormPanel() {
        RoundedPanel card = new RoundedPanel(UiTheme.PAPER, UiTheme.LINE,
                UiTheme.RADIUS_LARGE, true);
        card.setBorder(BorderFactory.createEmptyBorder(32, 40, 30, 40));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 0));
        brand.setOpaque(false);
        brand.setAlignmentX(LEFT_ALIGNMENT);
        RoundedPanel logo = new RoundedPanel(UiTheme.FOREST_900, 11);
        logo.setPreferredSize(new Dimension(36, 36));
        logo.setLayout(new BorderLayout());
        logo.add(new JLabel(new GlyphIcon(GlyphIcon.Glyph.LEAF, 20, UiTheme.LIME)),
                BorderLayout.CENTER);
        brand.add(logo);
        brand.add(UiComponents.label("EcoQuest", UiTheme.H3, UiTheme.INK));
        content.add(brand);
        content.add(UiComponents.spacer(0, 25));

        JLabel heading = UiComponents.label("Create your Eco Ranger", UiTheme.H1, UiTheme.INK);
        heading.setAlignmentX(LEFT_ALIGNMENT);
        content.add(heading);
        content.add(UiComponents.spacer(0, 7));

        JTextArea intro = UiComponents.body(
                "Choose the name your achievements will be remembered by.",
                UiTheme.BODY, UiTheme.INK_SOFT);
        intro.setAlignmentX(LEFT_ALIGNMENT);
        intro.setMaximumSize(new Dimension(460, 44));
        content.add(intro);
        content.add(UiComponents.spacer(0, 24));

        JLabel fieldLabel = UiComponents.label("EXPLORER NAME", UiTheme.TINY_BOLD, UiTheme.INK_SOFT);
        fieldLabel.setAlignmentX(LEFT_ALIGNMENT);
        content.add(fieldLabel);
        content.add(UiComponents.spacer(0, 6));

        nameField = new EcoTextField("e.g. River Ranger");
        nameField.setAlignmentX(LEFT_ALIGNMENT);
        nameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        nameField.addActionListener(event -> createProfile());
        content.add(nameField);
        content.add(UiComponents.spacer(0, 7));

        validationLabel = UiComponents.label(" ", UiTheme.TINY, UiTheme.DANGER);
        validationLabel.setAlignmentX(LEFT_ALIGNMENT);
        content.add(validationLabel);
        content.add(UiComponents.spacer(0, 10));

        RoundedPanel note = new RoundedPanel(UiTheme.MINT, UiTheme.RADIUS_SMALL);
        note.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        note.setLayout(new BorderLayout(9, 0));
        note.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));
        note.setAlignmentX(LEFT_ALIGNMENT);
        note.add(new JLabel(new GlyphIcon(GlyphIcon.Glyph.SHIELD, 20,
                UiTheme.FOREST_700)), BorderLayout.WEST);
        JTextArea noteText = UiComponents.body(
                "Your profile stores your name, eco-points, completed missions, "
                        + "environmental health and achievements.",
                UiTheme.TINY, UiTheme.INK_SOFT);
        noteText.setMaximumSize(new Dimension(420, 48));
        note.add(noteText, BorderLayout.CENTER);
        content.add(note);
        content.add(UiComponents.spacer(0, 22));

        EcoButton create = new EcoButton("Create My Profile", EcoButton.Variant.PRIMARY,
                GlyphIcon.Glyph.ARROW_RIGHT);
        create.setAlignmentX(LEFT_ALIGNMENT);
        create.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        create.setPreferredSize(new Dimension(360, 50));
        create.addActionListener(event -> createProfile());
        content.add(create);
        content.add(UiComponents.spacer(0, 10));

        EcoButton back = new EcoButton("Back to Welcome", EcoButton.Variant.GHOST,
                GlyphIcon.Glyph.ARROW_LEFT);
        back.setAlignmentX(LEFT_ALIGNMENT);
        back.addActionListener(event -> host.showScreen(ScreenId.WELCOME));
        content.add(back);

        content.add(UiComponents.vGlue());
        content.add(UiComponents.spacer(0, 14));
        JLabel savePath = UiComponents.label(
                "Progress is saved automatically to ecoquest-save.dat",
                UiTheme.TINY, UiTheme.MUTED);
        savePath.setAlignmentX(LEFT_ALIGNMENT);
        content.add(savePath);

        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private void createProfile() {
        String name = nameField == null ? "" : nameField.getText().trim();
        if (name.length() < 2) {
            validationLabel.setText("Please enter at least 2 characters.");
            nameField.requestFocusInWindow();
            return;
        }
        if (name.length() > 30) {
            validationLabel.setText("Please keep your name under 30 characters.");
            nameField.requestFocusInWindow();
            return;
        }
        validationLabel.setText(" ");
        try {
            session.startNewGame(name);
            host.showScreen(ScreenId.MAIN_MENU);
        } catch (RuntimeException ex) {
            showError("The profile could not be created.\n" + ex.getMessage());
        }
    }
}
