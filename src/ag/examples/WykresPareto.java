package ag.examples;

import ag.examples.Eksperymenty.Punkt;
import java.awt.*;
import java.util.List;
import javax.swing.*;

/** Okrąg i kropka w tym samym miejscu oznaczają trafienie. */
public class WykresPareto extends JPanel {
    private static final Color TLO = new Color(153, 165, 177);
    private static final Color DOKLADNY = new Color(0, 115, 115);
    private static final Color NSGA = new Color(203, 73, 21);
    private final List<Punkt> wszystkie, dokladny;
    private final List<List<Punkt>> historia;
    private final int maxM, maxV;
    private int pokolenie;

    WykresPareto(List<Punkt> wszystkie, List<Punkt> dokladny,
                 List<List<Punkt>> historia) {
        this.wszystkie = wszystkie;
        this.dokladny = dokladny;
        this.historia = historia;
        maxM = Math.max(1, wszystkie.stream().mapToInt(Punkt::masa).max().orElse(1));
        maxV = Math.max(1, wszystkie.stream().mapToInt(Punkt::wartosc).max().orElse(1));
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(820, 510));
    }

    static void pokaz(List<Punkt> wszystkie, List<Punkt> dokladny,
                      List<List<Punkt>> historia) {
        JFrame okno = new JFrame("Plecak: front Pareto");
        okno.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        WykresPareto wykres = new WykresPareto(wszystkie, dokladny, historia);
        JSlider suwak = new JSlider(0, historia.size() - 1, 0);
        suwak.setMajorTickSpacing(2);
        suwak.setMinorTickSpacing(1);
        suwak.setPaintTicks(true);
        suwak.setPaintLabels(true);
        suwak.setSnapToTicks(true);
        suwak.addChangeListener(e -> wykres.ustawPokolenie(suwak.getValue()));
        okno.add(wykres, BorderLayout.CENTER);
        okno.add(suwak, BorderLayout.SOUTH);
        okno.setMinimumSize(new Dimension(680, 490));
        okno.pack();
        okno.setLocationRelativeTo(null);
        okno.setVisible(true);
    }

    void ustawPokolenie(int t) {
        pokolenie = t;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D r = (Graphics2D) g.create();
        r.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        List<Punkt> front = historia.get(pokolenie);
        long trafienia = front.stream().filter(dokladny::contains).count();
        r.setColor(new Color(20, 52, 79));
        r.setFont(new Font("SansSerif", Font.BOLD, 18));
        r.drawString("Pokolenie " + pokolenie + "     |     Punkty dokładnego frontu w populacji: "
                + trafienia + " / " + dokladny.size(), 24, 31);
        r.setFont(new Font("SansSerif", Font.PLAIN, 14));
        r.setColor(TLO);
        r.fillOval(27, 55, 8, 8);
        r.setColor(Color.DARK_GRAY);
        r.drawString("Dopuszczalne wyniki", 45, 64);
        r.setColor(DOKLADNY);
        r.setStroke(new BasicStroke(2));
        r.drawOval(224, 51, 16, 16);
        r.drawString("Dokładny front", 248, 64);
        r.setColor(NSGA);
        r.fillOval(407, 54, 10, 10);
        r.drawString("Front NSGA-II w tym pokoleniu", 427, 64);

        int lewo = 65, dol = getHeight() - 55;
        double sx = (getWidth() - lewo - 40.0) / maxM;
        double sy = (dol - 115.0) / maxV;
        r.setStroke(new BasicStroke(1));
        r.setColor(Color.DARK_GRAY);
        r.drawString("Wartość [zł]", 23, 94);
        r.drawString("Masa [kg]", getWidth()/2 - 30, dol + 45);
        for (int m = 0; m <= maxM; m += Math.max(1, (maxM + 11)/12)) {
            int x = lewo + (int) Math.round(m * sx);
            r.setColor(new Color(224, 230, 235));
            r.drawLine(x, 115, x, dol);
            r.setColor(Color.DARK_GRAY);
            r.drawString("" + m, x - 5, dol + 23);
        }
        for (int v = 0; v <= maxV; v += Math.max(1, (maxV + 9)/10)) {
            int y = dol - (int) Math.round(v * sy);
            r.setColor(new Color(224, 230, 235));
            r.drawLine(lewo, y, getWidth() - 40, y);
            r.setColor(Color.DARK_GRAY);
            r.drawString("" + v, lewo - 31, y + 5);
        }
        r.drawLine(lewo, 115, lewo, dol);
        r.drawLine(lewo, dol, getWidth() - 40, dol);

        // Nakładamy trzy warstwy. W plecaku nie łączymy punktów odcinkami.
        r.setStroke(new BasicStroke(2));
        for (Punkt p : wszystkie) {
            int x = lewo + (int) Math.round(p.masa() * sx);
            int y = dol - (int) Math.round(p.wartosc() * sy);
            r.setColor(TLO);
            r.fillOval(x-4, y-4, 8, 8);
            if (dokladny.contains(p)) {
                r.setColor(DOKLADNY);
                r.drawOval(x-9, y-9, 18, 18);
            }
            if (front.contains(p)) {
                r.setColor(NSGA);
                r.fillOval(x-5, y-5, 10, 10);
            }
        }
        r.dispose();
    }
}
