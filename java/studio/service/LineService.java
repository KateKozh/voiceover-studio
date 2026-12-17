package studio.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import studio.model.AudioFile;
import studio.model.DialogLine;
import studio.model.LineStatus;
import studio.model.Revision;
import studio.model.VoiceCharacter;
import studio.repo.Studio;

/** Персонажи, реплики, аудиофайлы и правки заказчика. */
public class LineService {
    private final Studio studio;

    public LineService(Studio studio) {
        this.studio = studio;
    }

    public VoiceCharacter addCharacter(int orderId, String name, String description) {
        if (!studio.orders.exists(orderId)) {
            throw new StudioException("Заказ с id=" + orderId + " не найден");
        }
        return studio.characters.add(new VoiceCharacter(studio.characters.nextId(), orderId, name, description));
    }

    public DialogLine addLine(int characterId, String text, String timecode) {
        if (!studio.characters.exists(characterId)) {
            throw new StudioException("Персонаж с id=" + characterId + " не найден");
        }
        return studio.lines.add(new DialogLine(studio.lines.nextId(), characterId, text, timecode, LineStatus.NEW));
    }

    private DialogLine getLine(int lineId) {
        return studio.lines.findById(lineId)
                .orElseThrow(() -> new StudioException("Реплика с id=" + lineId + " не найдена"));
    }

    public void setLineStatus(int lineId, LineStatus status) {
        getLine(lineId).setStatus(status);
    }

    /**
     * Отбор реплик по заказу, персонажу и/или статусу (null означает «не фильтровать»).
     * O(n + k): множество персонажей заказа и один проход по репликам.
     */
    public List<DialogLine> filterLines(Integer orderId, Integer characterId, LineStatus status) {
        Set<Integer> characterIds = null;
        if (orderId != null) {
            characterIds = new HashSet<>();
            for (VoiceCharacter c : studio.characters.all()) {
                if (c.getOrderId() == orderId) {
                    characterIds.add(c.getId());
                }
            }
        }
        List<DialogLine> result = new ArrayList<>();
        for (DialogLine line : studio.lines.all()) {
            if (characterIds != null && !characterIds.contains(line.getCharacterId())) {
                continue;
            }
            if (characterId != null && line.getCharacterId() != characterId) {
                continue;
            }
            if (status != null && line.getStatus() != status) {
                continue;
            }
            result.add(line);
        }
        return result;
    }

    /** Регистрирует новую версию записи реплики и переводит её в статус «записана». */
    public AudioFile addAudioFile(int lineId, int actorId, String path, LocalDate created) {
        DialogLine line = getLine(lineId);
        if (!studio.actors.exists(actorId)) {
            throw new StudioException("Актёр с id=" + actorId + " не найден");
        }
        int version = 1 + (int) studio.audioFiles.all().stream().filter(a -> a.getLineId() == lineId).count();
        AudioFile file = studio.audioFiles.add(
                new AudioFile(studio.audioFiles.nextId(), lineId, actorId, path, version, created));
        line.setStatus(LineStatus.RECORDED);
        return file;
    }

    /** Фиксирует правку заказчика и переводит реплику в статус «на правке». */
    public Revision addRevision(int lineId, String comment, LocalDate created) {
        DialogLine line = getLine(lineId);
        Revision revision = studio.revisions.add(new Revision(studio.revisions.nextId(), lineId, comment, created));
        line.setStatus(LineStatus.REVISION);
        return revision;
    }
}
