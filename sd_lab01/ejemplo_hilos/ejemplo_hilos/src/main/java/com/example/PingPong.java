package com.example;

public class PingPong extends Thread {
    private String word;

    public PingPong(String s) {
        word = s;
    }

    public void run() {
        for (int i = 0; i < 3000; i++) {
            System.out.print(word);
            System.out.flush();
        }
    }

    public static void main(String[] args) {
        Thread tP = new PingPong("P");
        Thread tp = new PingPong("p");
        // tP.setPriority(Thread.MAX_PRIORITY);
        // tp.setPriority(Thread.MIN_PRIORITY);
        tp.start();
        tP.start();
    }
}