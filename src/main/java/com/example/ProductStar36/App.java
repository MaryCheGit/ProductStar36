package com.example.ProductStar36;

import java.io.File;

import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import service.ResultsProcessor;

public class App {
    public static void main(String[] args) {
        if (args.length < 2) {
            System.err.println("Usage: java -jar app.jar <keys-file> <answers-file>");
            System.exit(1);
        }

        ApplicationContext context = new AnnotationConfigApplicationContext("com.example.ProductStar36");
        ResultsProcessor resultsProcessor = context.getBean("resultsProcessor", ResultsProcessor.class);

        try {
            File keysFile = new File(args[0]);
            File answersFile = new File(args[1]);
            
            int totalScore = resultsProcessor.calculateTotalScore(keysFile, answersFile);
            System.out.println("Total score: " + totalScore);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}