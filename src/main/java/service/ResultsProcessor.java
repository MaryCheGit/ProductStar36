package service;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import exception.ExamProcessingException;

@Component("resultsProcessor")
public class ResultsProcessor {
    
    @Value("${exam.group1.score:1}")
    private int group1Score;
    
    @Value("${exam.group2.score:2}")
    private int group2Score;
    
    @Value("${exam.group3.score:3}")
    private int group3Score;
    
    @Value("${exam.group1.questions:1-4}")
    private String group1Questions;
    
    @Value("${exam.group2.questions:5-8}")
    private String group2Questions;
    
    @Value("${exam.group3.questions:9-10}")
    private String group3Questions;
    
    /**
     * Calculates total score based on keys file and student answers file
     * 
     * @param keysFile file with correct answers
     * @param answersFile file with student answers
     * @return total score
     * @throws ExamProcessingException if files cannot be read or processed
     */
    public int calculateTotalScore(File keysFile, File answersFile) {
        if (keysFile == null || answersFile == null) {
            throw new ExamProcessingException("Files cannot be null");
        }
        
        if (!keysFile.exists() || !keysFile.canRead()) {
            throw new ExamProcessingException("Keys file does not exist or cannot be read: " + keysFile.getPath());
        }
        
        if (!answersFile.exists() || !answersFile.canRead()) {
            throw new ExamProcessingException("Answers file does not exist or cannot be read: " + answersFile.getPath());
        }
        
        Map<Integer, String> correctAnswers = loadAnswersFromFile(keysFile);
        Map<Integer, String> studentAnswers = loadAnswersFromFile(answersFile);
        
        return calculateScore(correctAnswers, studentAnswers);
    }
    
    /**
     * Loads answers from a file into a map
     * 
     * @param file file containing answers in format "questionNumber - answer"
     * @return map of question number to answer
     */
    private Map<Integer, String> loadAnswersFromFile(File file) {
        Map<Integer, String> answers = new HashMap<>();
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                
                String[] parts = line.split(" - ");
                if (parts.length != 2) {
                    throw new ExamProcessingException("Invalid line format: " + line);
                }
                
                try {
                    int questionNumber = Integer.parseInt(parts[0].trim());
                    String answer = parts[1].trim();
                    answers.put(questionNumber, answer);
                } catch (NumberFormatException e) {
                    throw new ExamProcessingException("Invalid question number: " + parts[0], e);
                }
            }
        } catch (IOException e) {
            throw new ExamProcessingException("Error reading file: " + file.getPath(), e);
        }
        
        return answers;
    }
    
    /**
     * Calculates total score based on correct and student answers
     * 
     * @param correctAnswers map of correct answers
     * @param studentAnswers map of student answers
     * @return total score
     */
    private int calculateScore(Map<Integer, String> correctAnswers, Map<Integer, String> studentAnswers) {
        int totalScore = 0;
        
        for (Map.Entry<Integer, String> entry : studentAnswers.entrySet()) {
            int questionNumber = entry.getKey();
            String studentAnswer = entry.getValue();
            String correctAnswer = correctAnswers.get(questionNumber);
            
            if (correctAnswer != null && correctAnswer.equals(studentAnswer)) {
                totalScore += getScoreForQuestion(questionNumber);
            }
        }
        
        return totalScore;
    }
    
    /**
     * Gets the score for a specific question based on its group
     * 
     * @param questionNumber question number (1-10)
     * @return score for the question
     */
    private int getScoreForQuestion(int questionNumber) {
        if (isInGroup(questionNumber, group1Questions)) {
            return group1Score;
        } else if (isInGroup(questionNumber, group2Questions)) {
            return group2Score;
        } else if (isInGroup(questionNumber, group3Questions)) {
            return group3Score;
        }
        
        throw new ExamProcessingException("Question number " + questionNumber + " is not in any valid group");
    }
    
    /**
     * Checks if a question number falls within a group range
     * 
     * @param questionNumber question number to check
     * @param groupRange group range string (e.g., "1-4")
     * @return true if question number is in the group range
     */
    private boolean isInGroup(int questionNumber, String groupRange) {
        String[] parts = groupRange.split("-");
        if (parts.length != 2) {
            throw new ExamProcessingException("Invalid group range format: " + groupRange);
        }
        
        try {
            int start = Integer.parseInt(parts[0]);
            int end = Integer.parseInt(parts[1]);
            return questionNumber >= start && questionNumber <= end;
        } catch (NumberFormatException e) {
            throw new ExamProcessingException("Invalid numbers in group range: " + groupRange, e);
        }
    }
}