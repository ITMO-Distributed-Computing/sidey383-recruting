package ru.sidey383.posting.event;
import java.util.UUID;
public record VacancyClosedEvent(UUID eventId, Long vacancyId, int schemaVersion) {}
