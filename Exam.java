public class Exam extends Assessment {
    private double pointsEach;

    public Exam(int questions, int missed) {
        pointsEach = 100.0 / questions;
        double score = (questions - missed) * pointsEach;
        setScore((int) Math.round(score));
    }

    public double getPointsEach() {
        return pointsEach;
    }

    public static void main(String[] args) {
        Exam exam = new Exam(20, 3);
        System.out.println("Points each: " + exam.getPointsEach());
        System.out.println("Score: " + exam.getScore());
        System.out.println("Grade: " + exam.getGrade());
    }
}