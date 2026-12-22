package grafy;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.awt.event.KeyEvent;
import java.util.function.Supplier;

/**
 * GUI
 *
 * @author jstar/chatgpt
 */
class AlgorithmFrame extends JFrame {

    enum Mode {
        READ, SAVE, EDGES, CONSTRUCT
    };

    Supplier<GraphAlgorithm> factory;
    final GraphPanel panel = new GraphPanel();
    final MatrixPanel matrix = new MatrixPanel();
    final JTextArea data = new JTextArea();
    final JLabel status = new JLabel(" ");
    final JSpinner n, density, source = new JSpinner(new SpinnerNumberModel(0, 0, 19, 1));
    final JTextField seed = new JTextField("1", 10);
    final JCheckBox connected = new JCheckBox("Spójny", true), directed = new JCheckBox("Skierowany"), negative = new JCheckBox("Ujemne");
    final JSlider speed = new JSlider(0, 100, 50);
    final JComboBox<String> mode = new JComboBox<>(new String[]{"Porównanie", "Aktualizacja", "Iteracja k"});
    final JMenu runMenu = new JMenu("Run");
    Graph graph;
    AlgorithmController controller;
    boolean floyd, mst, kruskal;
    final JComboBox<Class<? extends GraphAlgorithm>> algorithms = new JComboBox<>();
    final JScrollPane dataScroll = new JScrollPane(data);
    JSplitPane split;
    boolean switching;

    AlgorithmFrame(Supplier<GraphAlgorithm> f) {
        factory = f;
        GraphAlgorithm a = f.get();
        floyd = a instanceof FloydWarshall;
        mst = a instanceof Prim || a instanceof Kruskal;
        kruskal = a instanceof Kruskal;
        setTitle(a.getClass().getSimpleName());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        n = new JSpinner(new SpinnerNumberModel(floyd ? 8 : 12, 5, floyd ? 10 : 20, 1));
        density = new JSpinner(new SpinnerNumberModel(30, 0, 100, 1));
        directed.setEnabled(!mst);
        negative.setEnabled(!(a instanceof Dijkstra));
        source.setEnabled(!floyd && !kruskal);
        mode.setVisible(floyd);
        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        JPanel p = new JPanel();
        p.add(new JLabel("N"));
        p.add(n);
        p.add(new JLabel("Gęstość %"));
        p.add(density);
        p.add(connected);
        p.add(directed);
        p.add(negative);
        p.add(new JLabel("Start v"));
        p.add(source);
        p.add(new JLabel("Seed"));
        p.add(seed);
        top.add(p);
        p = new JPanel();
        button(p, "Nowy graf", () -> {
            seed.setText(Long.toString(new java.util.Random().nextLong()));
            generate();
        });
        button(p, "Generuj z seed", this::generate);
        for (Class<? extends GraphAlgorithm> type : AlgorithmDiscovery.find(a.getClass())) {
            algorithms.addItem(type);
        }
        algorithms.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean selected, boolean focus) {
                return super.getListCellRendererComponent(list, value instanceof Class<?> c ? c.getSimpleName() : value, index, selected, focus);
            }
        });
        algorithms.setSelectedItem(a.getClass());
        algorithms.addActionListener(e -> switchAlgorithm());
        p.add(algorithms);
        button(p, "Reset", this::reset);
        button(p, "Start", () -> {
            ensureWorker();
            controller.start();
        });
        button(p, "Pauza", () -> controller.pause());
        button(p, "Krok", () -> {
            ensureWorker();
            controller.next();
        });
        p.add(new JLabel("Odstęp → ręczny"));
        p.add(speed);
        p.add(mode);
        top.add(p);
        add(top, BorderLayout.NORTH);
        data.setEditable(false);
        data.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        data.setLineWrap(true);
        split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panel, floyd ? matrix : dataScroll);
        split.setResizeWeight(.55);
        add(split);
        add(status, BorderLayout.SOUTH);
        speed.addChangeListener(e -> {
            if (controller != null) {
                controller.speed(delay());
            }
        });
        source.addChangeListener(e -> {
            if (graph != null) {
                reset();
            }
        });
        mode.addActionListener(e -> {
            if (graph != null) {
                reset();
            }
        });
        panel.editable = () -> controller != null && controller.worker == null;
        panel.moveListener = (v, x, y) -> {
            graph = graph.moved(v, x, y);
            panel.graph = graph;
            matrix.scale = graph.scale();
            matrix.negative = graph.edges.stream().anyMatch(edge -> edge.w() < 0);
            seed.setText("");
            reset();
        };

        panel.edgeListener = new GraphPanel.EdgeListener() {
            @Override
            public void add(int u, int v) {
                graph = graph.withEdge(u, v);
                graphChanged();
            }

            @Override
            public void del(int e) {
                graph = graph.withoutEdge(e);
                graphChanged();
            }
        };

        createMenu();
        setSize(1250, 750);
        setLocationByPlatform(true);
        generate();
    }

    private void graphChanged() {
        panel.graph = graph;

        matrix.scale = graph.scale();
        matrix.negative = graph.edges.stream()
                .anyMatch(edge -> edge.w() < 0);

        int count = graph.n();
        int max = graph.directed
                ? count * (count - 1)
                : count * (count - 1) / 2;

        density.setValue((int) Math.round(
                100.0 * graph.edges.size() / max));

        connected.setSelected(GraphIO.connected(graph));
        seed.setText("");

        reset();
    }

    void switchAlgorithm() {
        if (switching) {
            return;
        }
        Class<?> type = (Class<?>) algorithms.getSelectedItem();
        if (type == null || type == factory.get().getClass()) {
            return;
        }
        boolean nextFloyd = type == FloydWarshall.class;
        boolean nextMst = type == Prim.class || type == Kruskal.class;
        boolean nextDijkstra = type == Dijkstra.class;
        if (nextFloyd && graph.n() > 10 || nextMst && graph.directed
                || nextDijkstra && graph.edges.stream().anyMatch(e -> e.w() < 0)) {
            JOptionPane.showMessageDialog(this, "Graf niezgodny z algorytmem. Wygeneruj lub wczytaj zgodny graf.");
            switching = true;
            algorithms.setSelectedItem(factory.get().getClass());
            switching = false;
            return;
        }
        if (controller != null) {
            controller.cancel();
        }
        factory = () -> {
            try {
                return (GraphAlgorithm) type.getDeclaredConstructor().newInstance();
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
        };
        floyd = nextFloyd;
        mst = nextMst;
        kruskal = type == Kruskal.class;
        setTitle(type.getSimpleName());
        n.setModel(new SpinnerNumberModel(graph.n(), 5, floyd ? 10 : 20, 1));
        directed.setEnabled(!mst);
        if (mst) {
            directed.setSelected(false);
        }
        negative.setEnabled(!nextDijkstra);
        if (nextDijkstra) {
            negative.setSelected(false);
        }
        source.setEnabled(!floyd && !kruskal);
        mode.setVisible(floyd);
        int divider = split.getDividerLocation();
        split.setRightComponent(floyd ? matrix : dataScroll);
        split.setDividerLocation(divider);
        panel.dragged = -1;
        reset();
        revalidate();
    }

    void button(JPanel p, String name, Runnable r) {
        JButton b = new JButton(name);
        b.addActionListener(e -> r.run());
        p.add(b);
        int key = switch (name) {
            case "Nowy graf" ->
                KeyEvent.VK_N;
            case "Reset" ->
                KeyEvent.VK_F5;
            case "Start" ->
                KeyEvent.VK_F6;
            case "Pauza" ->
                KeyEvent.VK_F7;
            case "Krok" ->
                KeyEvent.VK_F8;
            default ->
                0;
        };
        menuItem(runMenu, name, key, key == KeyEvent.VK_N ? java.awt.event.InputEvent.CTRL_DOWN_MASK : 0, r);
    }

    void menuItem(JMenu menu, String name, int key, int modifiers, Runnable r) {
        JMenuItem item = new JMenuItem(name);
        if (key != 0) {
            item.setAccelerator(KeyStroke.getKeyStroke(key, modifiers));
        }
        item.addActionListener(e -> r.run());
        menu.add(item);
    }

    final void createMenu() {
        JMenuBar bar = new JMenuBar();
        JMenu file = new JMenu("Plik"), view = new JMenu("Widok");
        int ctrl = java.awt.event.InputEvent.CTRL_DOWN_MASK;
        menuItem(file, "Save graph", KeyEvent.VK_S, ctrl, () -> graphFile(Mode.SAVE));
        menuItem(file, "Read graph", KeyEvent.VK_O, ctrl, () -> graphFile(Mode.READ));
        menuItem(file, "Save edge list", KeyEvent.VK_E, ctrl, () -> graphFile(Mode.EDGES));
        menuItem(file, "Read edge list", KeyEvent.VK_C, ctrl, () -> graphFile(Mode.CONSTRUCT));
        file.addSeparator();
        menuItem(file, "Exit", KeyEvent.VK_Q, ctrl, () -> System.exit(0));
        JMenu fonts = new JMenu("Wielkość czcionki");
        ButtonGroup group = new ButtonGroup();
        String[] names = {"Small", "Medium", "Large"};
        int[] sizes = {12, 16, 20};
        int defaultFontNo = sizes.length / 2;
        setFontSize(sizes[defaultFontNo]);
        for (int i = 0; i < sizes.length; i++) {
            int size = sizes[i];
            JRadioButtonMenuItem item = new JRadioButtonMenuItem(names[i], i == defaultFontNo);
            item.addActionListener(e -> setFontSize(size));
            group.add(item);
            fonts.add(item);
        }
        view.add(fonts);
        bar.add(file);
        bar.add(runMenu);
        bar.add(view);
        setJMenuBar(bar);
    }

    void setFontSize(int size) {
        resizeFonts(getRootPane(), size);
        resizeFonts(matrix, size);
        resizeFonts(dataScroll, size);
        panel.repaint();
        matrix.repaint();
        revalidate();
        repaint();
    }

    void resizeFonts(Component c, int size) {
        if (c.getFont() != null) {
            c.setFont(c.getFont().deriveFont((float) size));
        }
        if (c instanceof JMenu menu) {
            for (Component child : menu.getMenuComponents()) {
                resizeFonts(child, size);
            }
        } else if (c instanceof Container container) {
            for (Component child : container.getComponents()) {
                resizeFonts(child, size);
            }
        }
    }

    void graphFile(Mode mode) {
        JFileChooser chooser = new JFileChooser();
        int result = mode == Mode.SAVE || mode == Mode.EDGES ? chooser.showSaveDialog(this) : chooser.showOpenDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            File file = chooser.getSelectedFile();
            if (mode == Mode.SAVE) {
                if (file.exists() && JOptionPane.showConfirmDialog(this, "Nadpisać plik?", "Save graph", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                    return;
                }
                GraphIO.write(graph, file);
            } else if (mode == Mode.EDGES) {
                if (file.exists() && JOptionPane.showConfirmDialog(this, "Nadpisać plik?", "Save graph", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                    return;
                }
                GraphIO.writeEdgeList(graph, file);
            } else if (mode == Mode.READ) {
                Graph loaded = GraphIO.read(file);
                if (loaded.n() > (floyd ? 10 : 100)) {
                    throw new IOException("Graf jest zbyt duży");
                }
                if (mst && loaded.directed) {
                    throw new IOException("Nie można zbudować MDR dla grafu skierowanego");
                }
                if (factory.get() instanceof Dijkstra && loaded.edges.stream().anyMatch(e -> e.w() < 0)) {
                    throw new IOException("Dijkstra i ujemne krawędzie?");
                }
                graph = loaded;
                n.setValue(graph.n());
                directed.setSelected(graph.directed);
                negative.setSelected(graph.edges.stream().anyMatch(e -> e.w() < 0));
                connected.setSelected(GraphIO.connected(graph));
                seed.setText("");
                installGraph();
            } else if (mode == Mode.CONSTRUCT) {
                Graph loaded = GraphIO.readEdges(file);
                if (loaded.n() > (floyd ? 10 : 20) || mst && loaded.directed
                        || factory.get() instanceof Dijkstra && loaded.edges.stream().anyMatch(e -> e.w() < 0)) {
                    throw new IOException("Graf niezgodny z algorytmem");
                }
                graph = loaded;
                n.setValue(graph.n());
                directed.setSelected(graph.directed);
                negative.setSelected(graph.edges.stream().anyMatch(e -> e.w() < 0));
                connected.setSelected(GraphIO.connected(graph));
                seed.setText("");
                installGraph();
            } else {
                throw new IOException("Unknown mode " + mode);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Błąd pliku", JOptionPane.ERROR_MESSAGE);
        }
    }

    void installGraph() {
        int count = graph.n();
        int max = graph.directed ? count * (count - 1) : count * (count - 1) / 2;
        density.setValue((int) Math.round(100.0 * graph.edges.size() / max));
        source.setModel(new SpinnerNumberModel(0, 0, count - 1, 1));
        panel.dragged = -1;
        panel.graph = graph;
        matrix.scale = graph.scale();
        matrix.negative = graph.edges.stream().anyMatch(e -> e.w() < 0);
        reset();
    }

    int delay() {
        return speed.getValue() == 100 ? -1 : 30 + speed.getValue() * 12;
    }

    final void generate() {
        try {
            int count = (Integer) n.getValue();
            graph = GraphGenerator.generate(count, (Integer) density.getValue(), connected.isSelected(), directed.isSelected(), negative.isSelected(), Long.parseLong(seed.getText()));
            installGraph();
        } catch (NumberFormatException e) {
            status.setText("Niepoprawne ziarno");
        }
    }

    void reset() {
        panel.edgeStart = -1;
        if (controller != null) {
            controller.cancel();
        }
        controller = new AlgorithmController(this);
        controller.speed(delay());
        GraphAlgorithm a = factory.get();
        a.init(graph, controller, mode.getSelectedIndex());
        if (floyd) {
            a.matrix = new double[graph.n()][graph.n()];
            for (int i = 0; i < graph.n(); i++) {
                java.util.Arrays.fill(a.matrix[i], Double.POSITIVE_INFINITY);
                a.matrix[i][i] = 0;
                for (Edge e : graph.from(i)) {
                    a.matrix[i][e.other(i)] = e.w();
                }
            }
        }
        showState(new AlgorithmState(a, "Gotowy"), 0);
    }

    void ensureWorker() {
        if (controller.worker != null) {
            return;
        }
        AlgorithmController c = controller;
        GraphAlgorithm a = factory.get();
        a.init(graph, c, mode.getSelectedIndex());
        int s = (Integer) source.getValue();
        c.worker = new Thread(() -> {
            try {
                a.run(s);
                if (!(a instanceof BellmanFord) && !(a instanceof FloydWarshall)) {
                    a.active = null;
                    a.current = -1;
                    a.step("Koniec");
                }
            } catch (InterruptedException ignored) {
            }
        }, "algorithm");
        c.worker.setDaemon(true);
        c.worker.start();
    }

    void showState(AlgorithmState s, int step) {
        panel.state = s;
        panel.repaint();
        matrix.state = s;
        matrix.repaint();
        data.setText(s.info);
        status.setText("Krok " + step + ": " + s.msg);
    }
}
