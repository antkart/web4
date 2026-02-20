package com.example.areachecker.service;

import org.springframework.stereotype.Service;

@Service
public class HitService {

    private boolean isStep05(double v) {
        double t = v * 2.0;
        return Math.abs(t - Math.rint(t)) < 1e-9;
    }

    private void validateR(double r) {
        if (r <= 0) {
            throw new IllegalArgumentException("R должен быть > 0");
        }

        if (r > 2 || !isStep05(r)) {
            throw new IllegalArgumentException("R должен быть из множества {0.5, 1, 1.5, 2}");
        }
    }


    public void validateForm(double x, double y, double r) {
        validateR(r);

        if (!Double.isFinite(x)) throw new IllegalArgumentException("X должен быть числом");
        if (x < -2 || x > 2 || !isStep05(x)) {
            throw new IllegalArgumentException("X должен быть из множества {-2,-1.5,-1,-0.5,0,0.5,1,1.5,2}");
        }

        if (!Double.isFinite(y)) throw new IllegalArgumentException("Y должен быть числом");
        if (y < -5 || y > 3) {
            throw new IllegalArgumentException("Y должен быть в диапазоне [-5; 3]");
        }
    }

    // Валидация для клика (X/Y НЕ ограничиваем)
    public void validateGraph(double x, double y, double r) {
        validateR(r);
        if (!Double.isFinite(x) || !Double.isFinite(y)) {
            throw new IllegalArgumentException("Некорректные координаты X/Y");
        }
    }

    public boolean isHit(double x, double y, double r) {
        boolean square = x >= 0 && y >= 0 && x <= r && y <= r;
        boolean quarterCircle = x >= 0 && y <= 0 && (x * x + y * y <= r * r);
        boolean triangle = x <= 0 && y <= 0 && y >= (-x - r);
        return square || quarterCircle || triangle;
    }
}
