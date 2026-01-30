import java.util.Scanner;

public class Tetris {

    static class Figure {
        int[][] blocks = { {1, 1} };
        int x = 4;
        int y = 0;

        void left() { x--; }
        void right() { x++; }
        void down() { y++; }
    }

    static class Field {
        int height = 10;
        int width = 10;
        int[][] board = new int[height][width];

        boolean canMove(Figure f, int dx, int dy) {
            for (int i = 0; i < f.blocks.length; i++) {
                for (int j = 0; j < f.blocks[i].length; j++) {
                    if (f.blocks[i][j] == 1) {
                        int nx = f.x + j + dx;
                        int ny = f.y + i + dy;
                        if (nx < 0 || nx >= width || ny < 0 || ny >= height) return false;
                        if (board[ny][nx] == 1) return false;
                    }
                }
            }
            return true;
        }

        void place(Figure f) {
            for (int i = 0; i < f.blocks.length; i++) {
                for (int j = 0; j < f.blocks[i].length; j++) {
                    if (f.blocks[i][j] == 1) {
                        int by = f.y + i;
                        int bx = f.x + j;
                        if (by >= 0 && by < height && bx >= 0 && bx < width) {
                            board[by][bx] = 1;
                        }
                    }
                }
            }
        }

        int removeFullLines() {
            int lines = 0;
            for (int i = height - 1; i >= 0; i--) {
                boolean full = true;
                for (int j = 0; j < width; j++) {
                    if (board[i][j] == 0) {
                        full = false;
                        break;
                    }
                }
                if (full) {
                    lines++;
                    for (int k = i; k > 0; k--) {
                        board[k] = board[k - 1].clone();
                    }
                    board[0] = new int[width];
                    i++;
                }
            }
            return lines;
        }

        void draw(Figure f, int score) {
            System.out.println("\nScore: " + score);
            for (int i = 0; i < height; i++) {
                System.out.print("|");
                for (int j = 0; j < width; j++) {
                    boolean isFigure = false;
                    for (int fi = 0; fi < f.blocks.length; fi++) {
                        for (int fj = 0; fj < f.blocks[fi].length; fj++) {
                            if (f.blocks[fi][fj] == 1 && f.y + fi == i && f.x + fj == j) {
                                System.out.print("$");
                                isFigure = true;
                            }
                        }
                    }
                    if (!isFigure) System.out.print(board[i][j] == 1 ? "$" : "_");
                }
                System.out.println("|");
            }
            System.out.print("+");
            for (int i = 0; i < width; i++) System.out.print("-");
            System.out.println("+");
        }
    }

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        System.out.println("1 - Play");
        System.out.println("2 - Exit");
        int choice = sc.nextInt();
        if (choice == 1) gameLoop();
    }

    static void gameLoop() throws Exception {
        Field field = new Field();
        Figure figure = new Figure();
        Scanner sc = new Scanner(System.in);
        int score = 0;

        while (true) {
            field.draw(figure, score);
            System.out.println("a-left d-right s-down q-exit");

            long startTime = System.currentTimeMillis();
            while (System.currentTimeMillis() - startTime < 500) {

                if (sc.hasNext()) {
                    char c = sc.next().charAt(0);
                    if (c == 'a' && field.canMove(figure, -1, 0)) figure.left();
                    if (c == 'd' && field.canMove(figure, 1, 0)) figure.right();
                    if (c == 's' && field.canMove(figure, 0, 1)) figure.down();
                    if (c == 'q') {
                        System.out.println("Game Over! Final score: " + score);
                        return;
                    }
                }
            }

            if (field.canMove(figure, 0, 1)) {
                figure.down();
            } else {
                field.place(figure);
                int cleared = field.removeFullLines();
                score += cleared * 100;
                figure = new Figure();

                if (!field.canMove(figure, 0, 0)) {
                    field.draw(figure, score);
                    System.out.println("GAME OVER! Final score: " + score);
                    break;
                }
            }
        }
    }
}
