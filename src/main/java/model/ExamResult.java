package model;

import java.util.Map;

public class ExamResult {
    private Map<Integer, String> correctAnswers;
    private Map<Integer, String> studentAnswers;
    private int totalScore;
    
    public ExamResult() {
    }
    
    public ExamResult(Map<Integer, String> correctAnswers, Map<Integer, String> studentAnswers) {
        this.correctAnswers = correctAnswers;
        this.studentAnswers = studentAnswers;
    }
    
    public Map<Integer, String> getCorrectAnswers() {
        return correctAnswers;
    }
    
    public void setCorrectAnswers(Map<Integer, String> correctAnswers) {
        this.correctAnswers = correctAnswers;
    }
    
    public Map<Integer, String> getStudentAnswers() {
        return studentAnswers;
    }
    
    public void setStudentAnswers(Map<Integer, String> studentAnswers) {
        this.studentAnswers = studentAnswers;
    }
    
    public int getTotalScore() {
        return totalScore;
    }
    
    public void setTotalScore(int totalScore) {
        this.totalScore = totalScore;
    }
}