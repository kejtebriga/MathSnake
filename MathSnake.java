import java.awt.*;
import java.awt.event.*;
import java.util.*;
import javax.swing.*;


public class MathSnake extends JFrame {

    GamePanel panel;
    JComboBox<String> opCombo;
    JComboBox<String> diffCombo;
    JButton startButton;

    public MathSnake() {
        setTitle("Math Snake");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

      
        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(220, 240, 220));

        topPanel.add(new JLabel("Račun:"));
        opCombo = new JComboBox<String>(new String[]{
            "Mešano",
            "Seštevanje +",
            "Odštevanje −",
            "Množenje ×"
        });
        opCombo.setFocusable(false);
        topPanel.add(opCombo);

        topPanel.add(new JLabel("  Težavnost:"));
        diffCombo = new JComboBox<String>(new String[]{"Lahka", "Srednja", "Težka"});
        diffCombo.setSelectedItem("Srednja");
        diffCombo.setFocusable(false);
        topPanel.add(diffCombo);

        startButton = new JButton("ZAČNI");
        startButton.setFocusable(false);
        startButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String op = (String) opCombo.getSelectedItem();
                String diff = (String) diffCombo.getSelectedItem();
                panel.startWithSettings(op, diff);
                startButton.setText("PONOVNO");
                panel.requestFocusInWindow();
            }
        });
        topPanel.add(startButton);

        
        panel = new GamePanel();
        panel.setPreferredSize(new Dimension(800, 540));

        
        setLayout(new BorderLayout());
        add(topPanel, BorderLayout.NORTH);
        add(panel, BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);

        
        panel.requestFocusInWindow();

        
        while (true) {
            panel.updateGame();
            panel.repaint();
            try {
                Thread.sleep(40);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    public static void main(String[] args) {
        new MathSnake();
    }
}



class GamePanel extends JPanel implements KeyListener, MouseListener {

    
    int GRID_W = 20;
    int GRID_H = 12;

    
    ArrayList<Cell> snake = new ArrayList<Cell>();
    int dirX = 1, dirY = 0;
    int nextDirX = 1, nextDirY = 0;
    boolean grow = false;
    boolean started = false;

    
    int frameCounter = 0;
    int stepsPerMove = 15;
    int initialStepsPerMove = 15;

    
    int score = 0;
    int lives = 5;
    boolean gameOver = false;
    Random rand = new Random();

    
    int a, b, answer;
    String op;

    
    ArrayList<NumberItem> numbers = new ArrayList<NumberItem>();

    
    String flashMsg = "";
    Color flashColor = Color.BLACK;
    int flashTimer = 0;

    
    String opMode = "Mešano";
    String diffMode = "Srednja";
    int maxAddNum = 20;
    int maxMulNum = 10;


    public GamePanel() {
        setBackground(Color.WHITE);
        setFocusable(true);
        addKeyListener(this);
        addMouseListener(this);
        initGame();
    }


    
    @Override
    public void keyPressed(KeyEvent e) {
        if (gameOver) return;
        if (!started) return;

        int code = e.getKeyCode();
        int newX = 0, newY = 0;

        if (code == KeyEvent.VK_UP)         { newX = 0;  newY = -1; }
        else if (code == KeyEvent.VK_DOWN)  { newX = 0;  newY = 1;  }
        else if (code == KeyEvent.VK_LEFT)  { newX = -1; newY = 0;  }
        else if (code == KeyEvent.VK_RIGHT) { newX = 1;  newY = 0;  }
        else return;

        if (newX == -dirX && newY == -dirY) return;

        nextDirX = newX;
        nextDirY = newY;
    }

    @Override
    public void keyReleased(KeyEvent e) {}

    @Override
    public void keyTyped(KeyEvent e) {}


    
    @Override
    public void mouseClicked(MouseEvent e) {
        requestFocusInWindow();
    }

    @Override
    public void mousePressed(MouseEvent e) {}
    @Override
    public void mouseReleased(MouseEvent e) {}
    @Override
    public void mouseEntered(MouseEvent e) {}
    @Override
    public void mouseExited(MouseEvent e) {}


    public void startWithSettings(String op, String diff) {
        opMode = op;
        diffMode = diff;

        if (diff.equals("Lahka")) {
            maxAddNum = 10;
            maxMulNum = 5;
            initialStepsPerMove = 20;
        } else if (diff.equals("Težka")) {
            maxAddNum = 50;
            maxMulNum = 12;
            initialStepsPerMove = 10;
        } else {
            maxAddNum = 20;
            maxMulNum = 10;
            initialStepsPerMove = 15;
        }

        initGame();
        started = true;
    }


    public void initGame() {
        snake.clear();
        snake.add(new Cell(7, 6));
        snake.add(new Cell(6, 6));
        snake.add(new Cell(5, 6));
        snake.add(new Cell(4, 6));
        snake.add(new Cell(3, 6));
        snake.add(new Cell(2, 6));

        dirX = 1; dirY = 0;
        nextDirX = 1; nextDirY = 0;
        grow = false;
        started = false;

        score = 0;
        lives = 5;
        gameOver = false;
        flashTimer = 0;
        frameCounter = 0;
        stepsPerMove = initialStepsPerMove;

        newEquation();
    }


    public void newEquation() {
        int type;
        if (opMode.equals("Seštevanje +")) type = 0;
        else if (opMode.equals("Odštevanje −")) type = 1;
        else if (opMode.equals("Množenje ×")) type = 2;
        else type = rand.nextInt(3);

        if (type == 0) {
            a = rand.nextInt(maxAddNum) + 1;
            b = rand.nextInt(maxAddNum) + 1;
            answer = a + b;
            op = "+";
        } else if (type == 1) {
            a = rand.nextInt(maxAddNum) + 2;
            b = rand.nextInt(a - 1) + 1;
            answer = a - b;
            op = "−";
        } else {
            a = rand.nextInt(maxMulNum) + 1;
            b = rand.nextInt(maxMulNum) + 1;
            answer = a * b;
            op = "×";
        }

        spawnNumbers();
    }


    public void spawnNumbers() {
        numbers.clear();
        addNumber(answer, true);

        int tries = 0;
        while (numbers.size() < 4 && tries < 100) {
            int delta = rand.nextInt(11) - 5;
            if (delta == 0) delta = 1;
            int fake = answer + delta;
            if (fake < 0) fake = 0;

            boolean exists = false;
            for (int i = 0; i < numbers.size(); i++) {
                if (numbers.get(i).value == fake) exists = true;
            }
            if (!exists) addNumber(fake, false);
            tries++;
        }
    }


    public void addNumber(int value, boolean correct) {
        for (int attempt = 0; attempt < 200; attempt++) {
            int x = rand.nextInt(GRID_W);
            int y = rand.nextInt(GRID_H);

            if (cellOnSnake(x, y)) continue;

            boolean occupied = false;
            for (int i = 0; i < numbers.size(); i++) {
                NumberItem n = numbers.get(i);
                if (n.x == x && n.y == y) occupied = true;
            }
            if (occupied) continue;

            numbers.add(new NumberItem(x, y, value, correct));
            return;
        }
    }


    public boolean cellOnSnake(int x, int y) {
        for (int i = 0; i < snake.size(); i++) {
            Cell c = snake.get(i);
            if (c.x == x && c.y == y) return true;
        }
        return false;
    }


    public void updateGame() {
        if (gameOver) return;
        if (flashTimer > 0) flashTimer--;
        if (!started) return;

        frameCounter++;
        if (frameCounter < stepsPerMove) return;
        frameCounter = 0;

        dirX = nextDirX;
        dirY = nextDirY;

        Cell head = snake.get(0);
        int newX = head.x + dirX;
        int newY = head.y + dirY;

        
        if (newX < 0) newX = GRID_W - 1;
        if (newX >= GRID_W) newX = 0;
        if (newY < 0) newY = GRID_H - 1;
        if (newY >= GRID_H) newY = 0;

        
        for (int i = 0; i < snake.size() - 1; i++) {
            Cell c = snake.get(i);
            if (c.x == newX && c.y == newY) {
                lives--;
                flashMsg = "Trk vase! Življenj: " + lives;
                flashColor = Color.RED;
                flashTimer = 30;
                if (lives <= 0) gameOver = true;
                else resetSnake();
                return;
            }
        }

        
        NumberItem hit = null;
        for (int i = 0; i < numbers.size(); i++) {
            NumberItem n = numbers.get(i);
            if (n.x == newX && n.y == newY) hit = n;
        }

        
        snake.add(0, new Cell(newX, newY));
        if (grow) {
            grow = false;
        } else {
            snake.remove(snake.size() - 1);
        }

        if (hit != null) {
            if (hit.correct) {
                score++;
                grow = true;
                flashMsg = "Pravilno! +1 točka";
                flashColor = new Color(0, 150, 0);
                flashTimer = 18;
                newEquation();
                if (stepsPerMove > 5) stepsPerMove--;
            } else {
                lives--;
                flashMsg = "Napačno! Pravilno je " + answer + ". Življenj: " + lives;
                flashColor = Color.RED;
                flashTimer = 30;
                numbers.remove(hit);
                if (snake.size() > 1) snake.remove(snake.size() - 1);
                if (lives <= 0) gameOver = true;
            }
        }
    }


    public void resetSnake() {
        snake.clear();
        snake.add(new Cell(7, 6));
        snake.add(new Cell(6, 6));
        snake.add(new Cell(5, 6));
        snake.add(new Cell(4, 6));
        snake.add(new Cell(3, 6));
        snake.add(new Cell(2, 6));
        dirX = 1; dirY = 0;
        nextDirX = 1; nextDirY = 0;
        grow = false;
        spawnNumbers();
    }


    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        
        int w = getWidth();
        int h = getHeight();
        int availW = w - 80;
        int availH = h - 180;
        int cellSize = Math.min(availW / GRID_W, availH / GRID_H);
        if (cellSize < 20) cellSize = 20;
        int boardW = cellSize * GRID_W;
        int boardH = cellSize * GRID_H;
        int offX = (w - boardW) / 2;
        int offY = 110;

        
        g.setFont(new Font("Arial", Font.BOLD, 18));
        g.setColor(Color.BLACK);
        g.drawString("Točke: " + score, 20, 25);
        g.drawString("Življenja: " + lives, 20, 50);

        g.setFont(new Font("Arial", Font.PLAIN, 14));
        g.setColor(new Color(80, 80, 80));
        g.drawString(opMode + "   " + diffMode, 20, 75);

        
        g.setFont(new Font("Arial", Font.BOLD, 32));
        g.setColor(Color.BLUE);
        String expr = a + " " + op + " " + b + " = ?";
        FontMetrics fm = g.getFontMetrics();
        g.drawString(expr, (w - fm.stringWidth(expr)) / 2, 80);

        
        g.setColor(new Color(240, 240, 240));
        g.fillRect(offX, offY, boardW, boardH);
        g.setColor(Color.BLACK);
        g.drawRect(offX, offY, boardW, boardH);

        
        int fontSize = Math.max(12, cellSize / 2);
        g.setFont(new Font("Arial", Font.BOLD, fontSize));
        for (int i = 0; i < numbers.size(); i++) {
            NumberItem n = numbers.get(i);
            int px = offX + n.x * cellSize;
            int py = offY + n.y * cellSize;

            g.setColor(Color.YELLOW);
            g.fillOval(px + 3, py + 3, cellSize - 6, cellSize - 6);
            g.setColor(Color.BLACK);
            g.drawOval(px + 3, py + 3, cellSize - 6, cellSize - 6);

            FontMetrics fmN = g.getFontMetrics();
            String s = "" + n.value;
            g.drawString(s,
                px + (cellSize - fmN.stringWidth(s)) / 2,
                py + cellSize / 2 + fontSize / 3);
        }

        
        for (int i = 0; i < snake.size(); i++) {
            Cell c = snake.get(i);
            int px = offX + c.x * cellSize;
            int py = offY + c.y * cellSize;

            if (i == 0) {
                g.setColor(new Color(0, 100, 0));
            } else {
                g.setColor(new Color(50, 180, 50));
            }
            g.fillRect(px + 2, py + 2, cellSize - 4, cellSize - 4);
        }

        
        if (flashTimer > 0) {
            g.setFont(new Font("Arial", Font.BOLD, 22));
            g.setColor(flashColor);
            FontMetrics fmF = g.getFontMetrics();
            g.drawString(flashMsg,
                (w - fmF.stringWidth(flashMsg)) / 2,
                offY + boardH + 35);
        }

        
        if (!started && !gameOver) {
            g.setFont(new Font("Arial", Font.BOLD, 18));
            g.setColor(new Color(60, 60, 60));
            String msg = "Izberi nastavitve in pritisni ZAČNI";
            FontMetrics fmM = g.getFontMetrics();
            g.drawString(msg,
                (w - fmM.stringWidth(msg)) / 2,
                offY + boardH + 35);
        }

        
        if (gameOver) {
            g.setFont(new Font("Arial", Font.BOLD, 50));
            g.setColor(Color.RED);
            String go = "KONEC IGRE";
            FontMetrics fmG = g.getFontMetrics();
            g.drawString(go,
                (w - fmG.stringWidth(go)) / 2,
                offY + boardH / 2 - 20);

            g.setFont(new Font("Arial", Font.BOLD, 24));
            g.setColor(Color.BLACK);
            String sc = "Tvoj rezultat: " + score + " točk";
            FontMetrics fmR = g.getFontMetrics();
            g.drawString(sc,
                (w - fmR.stringWidth(sc)) / 2,
                offY + boardH / 2 + 20);

            g.setFont(new Font("Arial", Font.PLAIN, 16));
            String pr = "Klikni PONOVNO za novo igro";
            FontMetrics fmP = g.getFontMetrics();
            g.drawString(pr,
                (w - fmP.stringWidth(pr)) / 2,
                offY + boardH / 2 + 55);
        }
    }
}


class Cell {
    int x, y;
    public Cell(int x, int y) {
        this.x = x;
        this.y = y;
    }
}


class NumberItem {
    int x, y;
    int value;
    boolean correct;

    public NumberItem(int x, int y, int value, boolean correct) {
        this.x = x;
        this.y = y;
        this.value = value;
        this.correct = correct;
    }
}