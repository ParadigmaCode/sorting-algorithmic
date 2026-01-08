package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class TriangleSwapPuzzle extends JFrame {

    int slices = 100;
    double thinkDelay = 0.1;

    Rectangle[] parts;
    Color[] currentColors;

    JPanel canvas;
    volatile boolean isMachineRunning = false;
    volatile boolean shouldStop = false;

    JLabel statusLabel = new JLabel("Система готова.");
    JButton startBtn, stopBtn, shuffleBtn, applyBtn;
    JTextField slicesInput, delayInput;
    String selectedAlgo = "";

    public TriangleSwapPuzzle() {
        setTitle("Ultimate Sorting Machine - Auto-Scale Edition");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(1000, 700));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

       
        JPanel settingsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        settingsPanel.setBackground(new Color(30, 30, 35));

        slicesInput = new JTextField(String.valueOf(slices), 5);
        delayInput = new JTextField(String.valueOf(thinkDelay), 6);
        applyBtn = new JButton("Применить и Сбросить");

        JLabel sL = new JLabel("Секций:"); sL.setForeground(Color.WHITE);
        JLabel dL = new JLabel("Задержка (мс):"); dL.setForeground(Color.WHITE);

        settingsPanel.add(sL); settingsPanel.add(slicesInput);
        settingsPanel.add(dL); settingsPanel.add(delayInput);
        settingsPanel.add(applyBtn);
        applyBtn.addActionListener(e -> applySettings());

    
        canvas = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                if (parts == null || parts.length == 0) return;

                int centerX = getWidth() / 2;
                int canvasHeight = getHeight();

             
                double h = (double) (canvasHeight - 60) / slices;

                for (int i = 0; i < slices; i++) {
                    if (parts[i] == null) continue;
                    g2d.setColor(currentColors[i]);

                    int dynamicX = centerX - (parts[i].width / 2);
                    int dynamicY = 30 + (int)(i * h);
                    int height = Math.max(1, (int)h);

                    g2d.fillRect(dynamicX, dynamicY, parts[i].width, height);
                }
            }
        };
        canvas.setBackground(new Color(20, 20, 20));

        
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setBackground(new Color(30, 30, 35));

        JPanel algoGrid = new JPanel(new GridLayout(2, 6, 5, 5));
        algoGrid.setOpaque(false);
        String[] allAlgos = {"Bubble", "Insertion", "Selection", "Cocktail", "Gnome", "Bogo", "Merge", "Heap", "Quick", "Shell", "Radix"};
        for (String a : allAlgos) {
            JButton b = new JButton(a);
            b.setFont(new Font("Arial", Font.PLAIN, 12));
            if (a.equals("Radix")) { b.setBackground(new Color(0, 100, 200)); b.setForeground(Color.WHITE); }
            b.addActionListener(e -> { selectedAlgo = a; statusLabel.setText("Выбран: " + a); });
            algoGrid.add(b);
        }

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 10));
        actionRow.setOpaque(false);
        shuffleBtn = new JButton("ПЕРЕМЕШАТЬ");
        startBtn = new JButton("▶ ЗАПУСК");
        stopBtn = new JButton("■ СТОП");

        actionRow.add(shuffleBtn); actionRow.add(startBtn); actionRow.add(stopBtn);

        statusLabel.setForeground(Color.GREEN);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statusLabel.setFont(new Font("Monospaced", Font.BOLD, 16));

        bottomPanel.add(algoGrid);
        bottomPanel.add(actionRow);
        bottomPanel.add(statusLabel);

        add(settingsPanel, BorderLayout.NORTH);
        add(canvas, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        startBtn.addActionListener(e -> startMachine());
        stopBtn.addActionListener(e -> shouldStop = true);
        shuffleBtn.addActionListener(e -> shuffle());

       
        addComponentListener(new ComponentAdapter() {
            public void componentResized(ComponentEvent e) { recomputeWidths(); }
        });

        setVisible(true);
        initData();
    }

    void initData() {
        try {
            slices = Integer.parseInt(slicesInput.getText());
            if (slices < 2) slices = 2;
        } catch (Exception e) { slices = 50; }

        parts = new Rectangle[slices];
        currentColors = new Color[slices];
        recomputeWidths();

        for (int i = 0; i < slices; i++) {
            currentColors[i] = Color.getHSBColor(i / (float) slices, 0.8f, 0.9f);
        }
    }

    void recomputeWidths() {
        if (parts == null || slices <= 0) return;
        int maxAvailableWidth = (int) (getWidth() * 0.9);
        if (maxAvailableWidth <= 0) maxAvailableWidth = 800;

        for (int i = 0; i < slices; i++) {
            int w = (int) (10 + (maxAvailableWidth - 10) * (i + 1) / (double) slices);
            if (parts[i] == null) parts[i] = new Rectangle();
            parts[i].width = w;
        }
        canvas.repaint();
    }

    void applySettings() {
        if (isMachineRunning) return;
        try {
            thinkDelay = Double.parseDouble(delayInput.getText().replace(',', '.'));
            initData();
            statusLabel.setText("Параметры обновлены.");
        } catch (Exception e) { JOptionPane.showMessageDialog(this, "Неверный формат чисел!"); }
    }

    boolean think() {
        if (shouldStop) return false;
        try {
            if (thinkDelay > 0) {
                long ms = (long) thinkDelay;
                int ns = (int) ((thinkDelay - ms) * 1_000_000);
                Thread.sleep(ms, ns);
            }
        } catch (Exception e) {}
        canvas.repaint();
        return !shouldStop;
    }

    void swapSlices(int i, int j) {
        Color tC = currentColors[i]; currentColors[i] = currentColors[j]; currentColors[j] = tC;
        int tW = parts[i].width; parts[i].width = parts[j].width; parts[j].width = tW;
    }

  
    void runBubble() { for(int i=0; i<slices-1; i++) for(int j=0; j<slices-i-1; j++) { if(shouldStop) return; if(parts[j].width > parts[j+1].width) { swapSlices(j, j+1); think(); } } }
    void runInsertion() { for(int i=1; i<slices; i++) { int j=i; while(j>0 && parts[j-1].width > parts[j].width) { if(shouldStop) return; swapSlices(j, j-1); think(); j--; } } }
    void runSelection() { for(int i=0; i<slices-1; i++) { int m=i; for(int j=i+1; j<slices; j++) if(parts[j].width < parts[m].width) m=j; swapSlices(m, i); think(); } }
    void runQuick(int l, int h) { if(l < h && !shouldStop) { int p = partition(l, h); runQuick(l, p - 1); runQuick(p + 1, h); } }
    int partition(int l, int h) {
        int v = parts[h].width, i = l - 1;
        for(int j=l; j<h; j++) { if(shouldStop) return i; if(parts[j].width < v) { i++; swapSlices(i, j); think(); } }
        swapSlices(i + 1, h); think(); return i + 1;
    }
    void runRadix() {
        int maxW = 0; for (Rectangle r : parts) maxW = Math.max(maxW, r.width);
        for (int exp = 1; maxW / exp > 0; exp *= 10) { if (shouldStop) return; countingSort(exp); }
    }
    void countingSort(int exp) {
        int[] count = new int[10]; int[] tW = new int[slices]; Color[] tC = new Color[slices];
        for(int i=0; i<slices; i++) count[(parts[i].width/exp)%10]++;
        for(int i=1; i<10; i++) count[i]+=count[i-1];
        for(int i=slices-1; i>=0; i--) { int d=(parts[i].width/exp)%10; int p=count[d]-1; tW[p]=parts[i].width; tC[p]=currentColors[i]; count[d]--; }
        for(int i=0; i<slices; i++) { if(shouldStop) return; parts[i].width=tW[i]; currentColors[i]=tC[i]; if(slices<200) think(); }
        think();
    }
    void runMerge(int l, int r) {
        if(l < r && !shouldStop) {
            int m=(l+r)/2; runMerge(l, m); runMerge(m+1, r);
            int i=l, j=m+1;
            while(i<=m && j<=r) { if(parts[i].width <= parts[j].width) i++; else { for(int k=j; k>i; k--) { swapSlices(k, k-1); think(); } i++; m++; j++; } }
        }
    }
    void runHeap() {
        for(int i=slices/2-1; i>=0; i--) heapify(slices, i);
        for(int i=slices - 1; i > 0; i--) { swapSlices(0, i); think(); heapify(i, 0); }
    }
    void heapify(int n, int i) {
        int l=i, left=2*i+1, r=2*i+2;
        if(left<n && parts[left].width > parts[l].width) l=left;
        if(r<n && parts[r].width > parts[l].width) l=r;
        if(l!=i) { swapSlices(i, l); think(); heapify(n, l); }
    }
    void runShell() { for(int g=slices/2; g>0; g/=2) for(int i=g; i<slices; i++) for(int j=i; j>=g && parts[j-g].width > parts[j].width; j-=g) { swapSlices(j, j-g); think(); } }
    void runCocktail() {
        boolean s=true; int st=0, en=slices-1;
        while(s && !shouldStop) {
            s=false; for(int i=st; i<en; i++) if(parts[i].width > parts[i+1].width) { swapSlices(i, i+1); s=true; think(); }
            if(!s) break; s=false; en--; for(int i=en-1; i>=st; i--) if(parts[i].width > parts[i+1].width) { swapSlices(i, i+1); s=true; think(); }
            st++;
        }
    }
    void runGnome() { int i=0; while(i<slices && !shouldStop) { if(i==0 || parts[i].width >= parts[i-1].width) i++; else { swapSlices(i, i-1); think(); i--; } } }
    void runBogo() { Random r = new Random(); while(!isSorted() && !shouldStop) { swapSlices(r.nextInt(slices), r.nextInt(slices)); think(); } }
    boolean isSorted() { for(int i=0; i<slices-1; i++) if(parts[i].width > parts[i+1].width) return false; return true; }

    void startMachine() {
        if (selectedAlgo.isEmpty() || isMachineRunning) return;
        shouldStop = false; isMachineRunning = true;
        new Thread(() -> {
            long sT = System.currentTimeMillis();
            runSelectedAlgorithm();
            isMachineRunning = false;
            statusLabel.setText(shouldStop ? "Остановлено." : "Готово за " + (System.currentTimeMillis() - sT) + " мс");
            canvas.repaint();
        }).start();
    }

    void runSelectedAlgorithm() {
        switch (selectedAlgo) {
            case "Bubble" -> runBubble(); case "Insertion" -> runInsertion(); case "Selection" -> runSelection();
            case "Cocktail" -> runCocktail(); case "Gnome" -> runGnome(); case "Merge" -> runMerge(0, slices - 1);
            case "Heap" -> runHeap(); case "Quick" -> runQuick(0, slices - 1); case "Shell" -> runShell();
            case "Bogo" -> runBogo(); case "Radix" -> runRadix();
        }
    }

    void shuffle() { if (isMachineRunning) return; Random r = new Random(); for(int i=0; i<slices*3; i++) swapSlices(r.nextInt(slices), r.nextInt(slices)); canvas.repaint(); }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception e) {}
        new TriangleSwapPuzzle();
    }
}