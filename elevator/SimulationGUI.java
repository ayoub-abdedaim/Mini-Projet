package elevator;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class SimulationGUI extends JFrame {
    private final Immeuble immeuble;
    private PanneauImmeuble panneauImmeuble;
    private PanneauInfo panneauInfo;
    private JTextArea logArea;
    private JButton btnDemarrer, btnArreter;
    private volatile boolean started = false;

    public SimulationGUI() {
        super("🏢 Simulation Ascenseur Intelligent - Multithreading");
        immeuble = new Immeuble();
        immeuble.setGui(this);
        initUI();
    }

    private void initUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        getContentPane().setBackground(new Color(30, 30, 40));

        // ─── Titre ───────────────────────────────────────────────
        JLabel titre = new JLabel("Simulation Ascenseur Intelligent", SwingConstants.CENTER);
        titre.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titre.setForeground(new Color(230, 230, 255));
        titre.setBorder(BorderFactory.createEmptyBorder(12, 0, 8, 0));
        add(titre, BorderLayout.NORTH);

        // ─── Centre : immeuble + info ─────────────────────────────
        JPanel centre = new JPanel(new BorderLayout(10, 0));
        centre.setBackground(new Color(30, 30, 40));

        panneauImmeuble = new PanneauImmeuble(immeuble);
        centre.add(panneauImmeuble, BorderLayout.CENTER);

        panneauInfo = new PanneauInfo(immeuble);
        centre.add(panneauInfo, BorderLayout.EAST);

        add(centre, BorderLayout.CENTER);

        // ─── Sud : log + boutons ──────────────────────────────────
        JPanel sud = new JPanel(new BorderLayout(6, 6));
        sud.setBackground(new Color(30, 30, 40));
        sud.setBorder(BorderFactory.createEmptyBorder(6, 10, 10, 10));

        logArea = new JTextArea(6, 50);
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        logArea.setBackground(new Color(20, 20, 30));
        logArea.setForeground(new Color(180, 255, 180));
        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 120)), "Journal des événements",
            0, 0, new Font("Segoe UI", Font.BOLD, 11), new Color(180, 180, 220)));
        sud.add(scroll, BorderLayout.CENTER);

        // Boutons
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 6));
        boutons.setBackground(new Color(30, 30, 40));

        btnDemarrer = creerBouton("▶  Démarrer", new Color(50, 180, 80));
        btnArreter  = creerBouton("■  Arrêter",  new Color(200, 60, 60));
        btnArreter.setEnabled(false);

        btnDemarrer.addActionListener(e -> {
            if (!started) {
                started = true;
                immeuble.demarrer();
                btnDemarrer.setEnabled(false);
                btnArreter.setEnabled(true);
                ajouterLog("=== Simulation démarrée ===");
            }
        });

        btnArreter.addActionListener(e -> {
            immeuble.arreter();
            btnArreter.setEnabled(false);
            ajouterLog("=== Simulation arrêtée ===");
        });

        boutons.add(btnDemarrer);
        boutons.add(btnArreter);
        sud.add(boutons, BorderLayout.SOUTH);

        add(sud, BorderLayout.SOUTH);

        pack();
        setMinimumSize(new Dimension(900, 680));
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JButton creerBouton(String texte, Color couleur) {
        JButton btn = new JButton(texte);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(couleur);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 22, 8, 22));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public void rafraichir() {
        SwingUtilities.invokeLater(() -> {
            panneauImmeuble.repaint();
            panneauInfo.rafraichir();
        });
    }

    public void ajouterLog(String msg) {
        SwingUtilities.invokeLater(() -> {
            logArea.append(msg + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }
}


// ═══════════════════════════════════════════════════════
//  PanneauImmeuble – dessin de l'immeuble et de l'ascenseur
// ═══════════════════════════════════════════════════════
class PanneauImmeuble extends JPanel {
    private static final int ETAGE_H   = 100;
    private static final int SHAFT_X   = 260;
    private static final int SHAFT_W   = 130;
    private static final int CABINE_H  = 80;
    private static final int PERSONNE_R = 14;

    private final Immeuble immeuble;

    public PanneauImmeuble(Immeuble immeuble) {
        this.immeuble = immeuble;
        setBackground(new Color(40, 40, 55));
        setPreferredSize(new Dimension(520, Ascenseur.NB_ETAGES * ETAGE_H + 20));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int totalH = Ascenseur.NB_ETAGES * ETAGE_H;

        // ── Fond immeuble ──────────────────────────────────────────
        g2.setColor(new Color(55, 55, 75));
        g2.fillRect(10, 10, SHAFT_X + SHAFT_W + 30, totalH);

        // ── Gaine ascenseur ───────────────────────────────────────
        g2.setColor(new Color(70, 70, 95));
        g2.fillRect(SHAFT_X, 10, SHAFT_W, totalH);
        g2.setColor(new Color(100, 100, 140));
        g2.setStroke(new BasicStroke(2));
        g2.drawRect(SHAFT_X, 10, SHAFT_W, totalH);

        // ── Étages ────────────────────────────────────────────────
        for (int i = 0; i < Ascenseur.NB_ETAGES; i++) {
            int etageNum = Ascenseur.NB_ETAGES - 1 - i; // étage 4 en haut
            int y = 10 + i * ETAGE_H;

            // Ligne de sol
            g2.setColor(new Color(160, 160, 190));
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawLine(10, y + ETAGE_H - 2, SHAFT_X + SHAFT_W + 30, y + ETAGE_H - 2);

            // Label étage
            g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
            g2.setColor(new Color(220, 220, 255));
            g2.drawString("Étage " + etageNum, 18, y + ETAGE_H / 2 + 5);

            // File d'attente
            dessinerFileAttente(g2, etageNum, y);
        }

        // ── Cabine ascenseur ──────────────────────────────────────
        dessinerCabine(g2, totalH);
    }

    private void dessinerFileAttente(Graphics2D g2, int etageNum, int yEtage) {
        Etage etage = immeuble.getEtages()[etageNum];
        List<Personne> file = etage.getFileAttente();
        int startX = 80;
        int cy = yEtage + ETAGE_H / 2;

        int idx = 0;
        for (Personne p : file) {
            int cx = startX + idx * (PERSONNE_R * 2 + 4);
            if (cx > SHAFT_X - 20) break;
            dessinerPersonne(g2, cx, cy, p, false);
            idx++;
        }
    }

    private void dessinerCabine(Graphics2D g2, int totalH) {
        Ascenseur asc = immeuble.getAscenseur();
        int etageNum = asc.getEtageActuel();
        int etageInv = Ascenseur.NB_ETAGES - 1 - etageNum;
        int cabineY = 10 + etageInv * ETAGE_H + (ETAGE_H - CABINE_H) / 2;

        // Ombre
        g2.setColor(new Color(0, 0, 0, 60));
        g2.fillRoundRect(SHAFT_X + 6, cabineY + 4, SHAFT_W - 10, CABINE_H, 10, 10);

        // Corps cabine
        GradientPaint gp = new GradientPaint(
            SHAFT_X + 2, cabineY, new Color(100, 140, 200),
            SHAFT_X + SHAFT_W - 8, cabineY + CABINE_H, new Color(60, 90, 150));
        g2.setPaint(gp);
        g2.fillRoundRect(SHAFT_X + 2, cabineY, SHAFT_W - 8, CABINE_H, 10, 10);

        // Bordure
        g2.setColor(new Color(180, 210, 255));
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(SHAFT_X + 2, cabineY, SHAFT_W - 8, CABINE_H, 10, 10);

        // Flèche direction
        dessinerFleche(g2, SHAFT_X + SHAFT_W / 2, cabineY, asc.isMontee());

        // Personnes dans cabine
        List<Personne> cabine = asc.getCabine();
        int startX = SHAFT_X + 10;
        for (int i = 0; i < cabine.size(); i++) {
            int cx = startX + i * (PERSONNE_R * 2 + 3);
            int cy = cabineY + CABINE_H / 2;
            dessinerPersonne(g2, cx, cy, cabine.get(i), true);
        }
    }

    private void dessinerPersonne(Graphics2D g2, int cx, int cy, Personne p, boolean inCabine) {
        // Corps (cercle)
        g2.setColor(p.getCouleur());
        g2.fillOval(cx - PERSONNE_R, cy - PERSONNE_R, PERSONNE_R * 2, PERSONNE_R * 2);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawOval(cx - PERSONNE_R, cy - PERSONNE_R, PERSONNE_R * 2, PERSONNE_R * 2);

        // Numéro
        g2.setFont(new Font("Segoe UI", Font.BOLD, 9));
        String label = String.valueOf(p.getEtageDestination());
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(Color.WHITE);
        g2.drawString(label, cx - fm.stringWidth(label) / 2, cy + fm.getAscent() / 2 - 1);
    }

    private void dessinerFleche(Graphics2D g2, int x, int y, boolean montee) {
        g2.setColor(montee ? new Color(80, 255, 120) : new Color(255, 120, 80));
        g2.setFont(new Font("Segoe UI", Font.BOLD, 22));
        String arrow = montee ? "▲" : "▼";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(arrow, x - fm.stringWidth(arrow) / 2,
            montee ? y - 2 : y + 18);
    }
}


// ═══════════════════════════════════════════════════════
//  PanneauInfo – panneau d'informations à droite
// ═══════════════════════════════════════════════════════
class PanneauInfo extends JPanel {
    private final Immeuble immeuble;
    private JLabel lblEtage, lblDirection, lblCapacite;
    private JLabel[] lblDestinations;

    public PanneauInfo(Immeuble immeuble) {
        this.immeuble = immeuble;
        setBackground(new Color(25, 25, 38));
        setPreferredSize(new Dimension(200, 0));
        setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        initComponents();
    }

    private void initComponents() {
        add(creerTitrePanneau("État Ascenseur"));
        add(Box.createVerticalStrut(10));

        lblEtage = creerLabel("Étage : 0");
        lblDirection = creerLabel("Direction : ↑ Montée");
        lblCapacite = creerLabel("Passagers : 0 / 4");
        add(lblEtage);
        add(Box.createVerticalStrut(5));
        add(lblDirection);
        add(Box.createVerticalStrut(5));
        add(lblCapacite);
        add(Box.createVerticalStrut(16));

        add(creerTitrePanneau("Destinations"));
        add(Box.createVerticalStrut(8));

        JPanel destPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        destPanel.setBackground(new Color(25, 25, 38));
        destPanel.setMaximumSize(new Dimension(200, 40));
        lblDestinations = new JLabel[4];
        for (int i = 0; i < 4; i++) {
            lblDestinations[i] = new JLabel("-");
            lblDestinations[i].setFont(new Font("Segoe UI", Font.BOLD, 14));
            lblDestinations[i].setForeground(new Color(255, 200, 80));
            lblDestinations[i].setOpaque(true);
            lblDestinations[i].setBackground(new Color(60, 50, 20));
            lblDestinations[i].setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 140, 40)),
                BorderFactory.createEmptyBorder(3, 8, 3, 8)));
            destPanel.add(lblDestinations[i]);
        }
        add(destPanel);
        add(Box.createVerticalStrut(16));

        add(creerTitrePanneau("Files d'attente"));
        add(Box.createVerticalStrut(8));

        for (int i = Ascenseur.NB_ETAGES - 1; i >= 0; i--) {
            add(creerLabelEtage(i));
        }

        add(Box.createVerticalGlue());
    }

    private JLabel creerTitrePanneau(String texte) {
        JLabel l = new JLabel(texte);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(new Color(160, 160, 220));
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private JLabel creerLabel(String texte) {
        JLabel l = new JLabel(texte);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        l.setForeground(new Color(210, 210, 240));
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private JLabel creerLabelEtage(int num) {
        JLabel l = new JLabel("Étage " + num + " : 0 pers.");
        l.setFont(new Font("Monospaced", Font.PLAIN, 11));
        l.setForeground(new Color(160, 220, 160));
        l.setAlignmentX(LEFT_ALIGNMENT);
        l.setName("etage_" + num);
        add(l); // will be found by name
        return l;
    }

    public void rafraichir() {
        Ascenseur asc = immeuble.getAscenseur();
        lblEtage.setText("Étage actuel : " + asc.getEtageActuel());
        lblDirection.setText("Direction : " + (asc.isMontee() ? "↑ Montée" : "↓ Descente"));

        List<Personne> cabine = asc.getCabine();
        lblCapacite.setText("Passagers : " + cabine.size() + " / " + Ascenseur.CAPACITE_MAX);

        // Destinations
        for (int i = 0; i < 4; i++) {
            if (i < cabine.size()) {
                lblDestinations[i].setText(String.valueOf(cabine.get(i).getEtageDestination()));
                lblDestinations[i].setBackground(new Color(80, 60, 10));
            } else {
                lblDestinations[i].setText("-");
                lblDestinations[i].setBackground(new Color(40, 40, 50));
            }
        }

        // Files d'attente - chercher par name
        for (Component c : getComponents()) {
            if (c instanceof JLabel) {
                JLabel l = (JLabel) c;
                String name = l.getName();
                if (name != null && name.startsWith("etage_")) {
                    int num = Integer.parseInt(name.substring(6));
                    int nb = immeuble.getEtages()[num].getFileAttente().size();
                    l.setText("Étage " + num + " : " + nb + " pers.");
                    l.setForeground(nb > 0 ? new Color(255, 200, 100) : new Color(120, 180, 120));
                }
            }
        }
    }
}
