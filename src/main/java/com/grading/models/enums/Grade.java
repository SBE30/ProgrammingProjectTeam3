package com.grading.models.enums;

public enum Grade {

    AP(4.0) , A(4.0) , AM(3.7) , BP(3.3) , B(3) , BM(2.7),
    CP(2.3) , C(2) , CM(1.7),DP(1.3),D(1),F(0);


    private final double grade;

    private Grade(double grade)
    {
        this.grade = grade;
    }
    public double getGrade()
    {
        return this.grade;
    }
}