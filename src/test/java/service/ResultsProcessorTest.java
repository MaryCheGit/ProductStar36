package service;

import static org.junit.Assert.assertEquals;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import config.AppConfig;
import exception.ExamProcessingException;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = AppConfig.class)
public class ResultsProcessorTest {
    
    @Autowired
    private ResultsProcessor resultsProcessor;
    
    private File tempKeysFile;
    private File tempAnswersFile;
    
    @Before
    public void setUp() throws IOException {
        tempKeysFile = File.createTempFile("keys", ".txt");
        tempAnswersFile = File.createTempFile("answers", ".txt");
        
        tempKeysFile.deleteOnExit();
        tempAnswersFile.deleteOnExit();
    }
    
    @Test
    public void testCalculateTotalScore_AllCorrect() throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(tempKeysFile))) {
            writer.println("1 - A");
            writer.println("2 - Б");
            writer.println("3 - В");
            writer.println("4 - Г");
            writer.println("5 - A");
            writer.println("6 - Б");
            writer.println("7 - В");
            writer.println("8 - Г");
            writer.println("9 - A");
            writer.println("10 - Б");
        }
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(tempAnswersFile))) {
            writer.println("1 - A");
            writer.println("2 - Б");
            writer.println("3 - В");
            writer.println("4 - Г");
            writer.println("5 - A");
            writer.println("6 - Б");
            writer.println("7 - В");
            writer.println("8 - Г");
            writer.println("9 - A");
            writer.println("10 - Б");
        }
        
        int totalScore = resultsProcessor.calculateTotalScore(tempKeysFile, tempAnswersFile);
        assertEquals(18, totalScore);
    }
    
    @Test
    public void testCalculateTotalScore_SomeCorrect() throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(tempKeysFile))) {
            writer.println("1 - A");
            writer.println("2 - Б");
            writer.println("3 - В");
            writer.println("4 - Г");
            writer.println("5 - A");
            writer.println("6 - Б");
            writer.println("7 - В");
            writer.println("8 - Г");
            writer.println("9 - A");
            writer.println("10 - Б");
        }
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(tempAnswersFile))) {
            writer.println("1 - A");
            writer.println("2 - X");
            writer.println("3 - В");
            writer.println("4 - Y");
            writer.println("5 - A");
            writer.println("6 - Z");
            writer.println("7 - В");
            writer.println("8 - X");
            writer.println("9 - A");
            writer.println("10 - Y");
        }
        
        int totalScore = resultsProcessor.calculateTotalScore(tempKeysFile, tempAnswersFile);
        assertEquals(9, totalScore);
    }
    
    @Test
    public void testCalculateTotalScore_NoCorrectAnswers() throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(tempKeysFile))) {
            writer.println("1 - A");
            writer.println("2 - Б");
        }
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(tempAnswersFile))) {
            writer.println("1 - B");
            writer.println("2 - C");
        }
        
        int totalScore = resultsProcessor.calculateTotalScore(tempKeysFile, tempAnswersFile);
        assertEquals(0, totalScore);
    }
    
    @Test(expected = ExamProcessingException.class)
    public void testCalculateTotalScore_NullKeysFile() throws IOException {
        resultsProcessor.calculateTotalScore(null, tempAnswersFile);
    }
    
    @Test(expected = ExamProcessingException.class)
    public void testCalculateTotalScore_NullAnswersFile() throws IOException {
        resultsProcessor.calculateTotalScore(tempKeysFile, null);
    }
    
    @Test(expected = ExamProcessingException.class)
    public void testCalculateTotalScore_KeysFileDoesNotExist() {
        File nonExistentFile = new File("/nonexistent/file.txt");
        resultsProcessor.calculateTotalScore(nonExistentFile, tempAnswersFile);
    }
    
    @Test(expected = ExamProcessingException.class)
    public void testCalculateTotalScore_InvalidFileFormat() throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(tempKeysFile))) {
            writer.println("1 A");
        }
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(tempAnswersFile))) {
            writer.println("1 - A");
        }
        
        resultsProcessor.calculateTotalScore(tempKeysFile, tempAnswersFile);
    }
    
    @Test
    public void testCalculateTotalScore_WithEmptyLines() throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(tempKeysFile))) {
            writer.println("1 - A");
            writer.println("");
            writer.println("2 - Б");
            writer.println("   ");
            writer.println("3 - В");
        }
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(tempAnswersFile))) {
            writer.println("1 - A");
            writer.println("2 - Б");
            writer.println("3 - В");
        }
        
        int totalScore = resultsProcessor.calculateTotalScore(tempKeysFile, tempAnswersFile);
        assertEquals(3, totalScore);
    }
    
    @Test
    public void testCalculateTotalScore_AnswersWithExtraSpaces() throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(tempKeysFile))) {
            writer.println("1 - A");
        }
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(tempAnswersFile))) {
            writer.println("1   -   A  ");
        }
        
        int totalScore = resultsProcessor.calculateTotalScore(tempKeysFile, tempAnswersFile);
        assertEquals(1, totalScore);
    }
    
    @Test
    public void testCalculateTotalScore_DifferentScoreGroups() throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(tempKeysFile))) {
            writer.println("1 - A");
            writer.println("5 - A");
            writer.println("9 - A");
        }
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(tempAnswersFile))) {
            writer.println("1 - A");
            writer.println("5 - A");
            writer.println("9 - A");
        }
        
        int totalScore = resultsProcessor.calculateTotalScore(tempKeysFile, tempAnswersFile);
        assertEquals(6, totalScore);
    }
}