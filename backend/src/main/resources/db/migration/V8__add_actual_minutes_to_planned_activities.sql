-- V8: Adiciona rastreabilidade de minutos efetivamente estudados em planned_activities
-- Migration aditiva e não-destrutiva para cumprimento dos requisitos da TASK-019

ALTER TABLE planned_activities 
ADD COLUMN IF NOT EXISTS actual_minutes_studied INT NOT NULL DEFAULT 0;
