package com.example.virtualpet.controller;

import com.example.virtualpet.model.Pet;

public class PetController {
    private static final double SPEED = 180.0;
    private static final double ARRIVAL_EPSILON = 0.5;

    private final Pet pet;
    private double targetX;
    private double targetY;
    private boolean hasTarget;

    public PetController(Pet pet) {
        this.pet = pet;
    }

    public Pet getPet() {
        return pet;
    }

    public boolean isMoving() {
        return hasTarget;
    }

    public void moveTowards(double x, double y) {
        targetX = x;
        targetY = y;
        hasTarget = true;
    }

    public void stop() {
        hasTarget = false;
    }

    public void update(double elapsedSeconds) {
        if (!hasTarget || elapsedSeconds <= 0) {
            return;
        }

        double dx = targetX - pet.getX();
        double dy = targetY - pet.getY();
        double distance = Math.hypot(dx, dy);
        double step = SPEED * Math.min(elapsedSeconds, 0.05);

        if (distance <= Math.max(step, ARRIVAL_EPSILON)) {
            pet.moveTo(targetX, targetY);
            hasTarget = false;
            return;
        }

        pet.moveTo(
                pet.getX() + dx / distance * step,
                pet.getY() + dy / distance * step);
    }
}
