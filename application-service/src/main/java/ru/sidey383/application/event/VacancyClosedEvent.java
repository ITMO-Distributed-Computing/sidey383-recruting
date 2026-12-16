package ru.sidey383.application.event;
import java.util.UUID;
public record VacancyClosedEvent(UUID eventId, Long vacancyId, int schemaVersion) {}
