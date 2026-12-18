import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.LinkedList;
import java.util.Random;

public class SnakeGame extends JFrame {
    public SnakeGame() {
        setTitle("Snake Game - TP5");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        add(new GamePanel());
        pack();
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SnakeGame().setVisible(true));
    }

    private static class GamePanel extends JPanel {
        private static final int CELL_SIZE = 20;
        private static final int COLUMNS = 30;
        private static final int ROWS = 30;
        private static final int BOARD_WIDTH = COLUMNS * CELL_SIZE;
        private static final int BOARD_HEIGHT = ROWS * CELL_SIZE;

        private final LinkedList<Point> snake = new LinkedList<>();
        private final Random random = new Random();
        private final Timer gameTimer;
        private Point food;
        private int dx = 1;
        private int dy = 0;
        private int score = 0;
        private boolean gameOver = false;

        GamePanel() {
            setPreferredSize(new Dimension(BOARD_WIDTH, BOARD_HEIGHT));
            setBackground(new Color(20, 25, 32));
            setFocusable(true);
            setDoubleBuffered(true);
            setupKeyBindings();
            resetGame();
            gameTimer = new Timer(120, this::updateGame);
            gameTimer.start();
            SwingUtilities.invokeLater(this::requestFocusInWindow);
        }

        private void setupKeyBindings() {
            bindKey("UP", KeyEvent.VK_UP, 0, -1);
            bindKey("DOWN", KeyEvent.VK_DOWN, 0, 1);
            bindKey("LEFT", KeyEvent.VK_LEFT, -1, 0);
            bindKey("RIGHT", KeyEvent.VK_RIGHT, 1, 0);
            getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_R, 0), "restart");
            getActionMap().put("restart", new AbstractAction() {
                @Override public void actionPerformed(ActionEvent e) { resetGame(); }
            });
        }

        private void bindKey(String name, int keyCode, int newDx, int newDy) {
            getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(keyCode, 0), name);
            getActionMap().put(name, new AbstractAction() {
                @Override public void actionPerformed(ActionEvent e) {
                    // Prevent the snake from reversing directly into itself.
                    if (newDx != -dx || newDy != -dy) {
                        dx = newDx;
                        dy = newDy;
                    }
                }
            });
        }

        private void resetGame() {
            snake.clear();
            snake.add(new Point(8, 8));
            snake.add(new Point(7, 8));
            snake.add(new Point(6, 8));
            dx = 1;
            dy = 0;
            score = 0;
            gameOver = false;
            placeFood();
            repaint();
            if (gameTimer != null) {
                gameTimer.setDelay(120);
                gameTimer.start();
            }
        }

        private void placeFood() {
            do {
                food = new Point(random.nextInt(COLUMNS), random.nextInt(ROWS));
            } while (snake.contains(food));
        }

        private void updateGame(ActionEvent event) {
            if (gameOver) return;

            Point head = new Point(snake.getFirst().x + dx, snake.getFirst().y + dy);
            boolean eating = head.equals(food);

            // Check wall collision.
            if (head.x < 0 || head.x >= COLUMNS || head.y < 0 || head.y >= ROWS) {
                endGame();
                return;
            }

            // The tail moves away on a normal step, so exclude it from collision checking.
            int bodyLimit = eating ? snake.size() : snake.size() - 1;
            for (int i = 0; i < bodyLimit; i++) {
                if (head.equals(snake.get(i))) {
                    endGame();
                    return;
                }
            }

            snake.addFirst(head);
            if (eating) {
                score += 10;
                placeFood();
                // Increase speed gradually as the score grows.
                if (score % 50 == 0) gameTimer.setDelay(Math.max(55, gameTimer.getDelay() - 8));
            } else {
                snake.removeLast();
            }
            repaint();
        }

        private void endGame() {
            gameOver = true;
            gameTimer.stop();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Grid.
            g.setColor(new Color(36, 43, 53));
            for (int x = 0; x <= BOARD_WIDTH; x += CELL_SIZE) g.drawLine(x, 0, x, BOARD_HEIGHT);
            for (int y = 0; y <= BOARD_HEIGHT; y += CELL_SIZE) g.drawLine(0, y, BOARD_WIDTH, y);

            // Food.
            g.setColor(new Color(245, 90, 85));
            g.fillOval(food.x * CELL_SIZE + 3, food.y * CELL_SIZE + 3, CELL_SIZE - 6, CELL_SIZE - 6);

            // Snake.
            for (int i = 0; i < snake.size(); i++) {
                Point part = snake.get(i);
                g.setColor(i == 0 ? new Color(120, 220, 140) : new Color(65, 175, 105));
                g.fillRoundRect(part.x * CELL_SIZE + 1, part.y * CELL_SIZE + 1,
                        CELL_SIZE - 2, CELL_SIZE - 2, 7, 7);
            }

            g.setColor(Color.WHITE);
            g.setFont(new Font("SansSerif", Font.BOLD, 16));
            g.drawString("Score: " + score, 10, 22);

            if (gameOver) {
                g.setColor(new Color(0, 0, 0, 175));
                g.fillRect(0, 0, BOARD_WIDTH, BOARD_HEIGHT);
                g.setColor(Color.WHITE);
                g.setFont(new Font("SansSerif", Font.BOLD, 32));
                String message = "GAME OVER";
                FontMetrics fm = g.getFontMetrics();
                g.drawString(message, (BOARD_WIDTH - fm.stringWidth(message)) / 2, BOARD_HEIGHT / 2 - 10);
                g.setFont(new Font("SansSerif", Font.PLAIN, 17));
                String restart = "Score: " + score + "   |   Press R to restart";
                fm = g.getFontMetrics();
                g.drawString(restart, (BOARD_WIDTH - fm.stringWidth(restart)) / 2, BOARD_HEIGHT / 2 + 25);
            }
            g.dispose();
        }
    }
}
