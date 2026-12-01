package cn.edu.whut.sept.zuul;

/**
 * 程序的入口类，负责启动游戏。
 * 创建 Game 对象并调用其 play 方法，开始文本冒险游戏的主循环。
 *
 * @author XLL-22
 * @version 1.0
 */
public class Main {

    /**
     * 程序入口方法。
     * @param args 命令行参数，本程序未使用
     */
    public static void main(String[] args) {
        Game game = new Game();
        game.play();
    }
}
