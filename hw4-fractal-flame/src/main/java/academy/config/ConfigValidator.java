package academy.config;

import java.util.ArrayList;
import java.util.List;

public class ConfigValidator {
    public List<String> validate(FlameConfig config) {
        List<String> errors = new ArrayList<>();
        if (config.size() == null) {
            errors.add("Размер изображения не указан");
        } else {
            if (config.size().width() <= 0) {
                errors.add("Ширина должна быть положительной");
            }
            if (config.size().height() <= 0) {
                errors.add("Высота должна быть положительной");
            }
        }
        if (config.iterationCount() <= 0) {
            errors.add("Число итераций должно быть положительным");
        }
        if (config.threads() <= 0) {
            errors.add("Потоков должно быть не меньше 1");
        }
        if (config.functions() == null || config.functions().isEmpty()) {
            errors.add("Нужна хотя бы одна функция трансформации");
        } else {
            config.functions().stream()
                    .filter(f -> f.weight() <= 0)
                    .findAny()
                    .ifPresent(f -> errors.add("Веса функций должны быть положительными"));
        }
        if (config.affineParams() == null || config.affineParams().isEmpty()) {
            errors.add("Нужно минимум одно аффинное преобразование");
        }
        if (config.gammaCorrection() && config.gamma() <= 0) {
            errors.add("Гамма должна быть > 0 при включённой коррекции");
        }
        if (config.symmetryLevel() < 1) {
            errors.add("Уровень симметрии должен быть >= 1");
        }
        return errors;
    }

    public void validateOrThrow(FlameConfig config) {
        List<String> errors = validate(config);
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(String.join("; ", errors));
        }
    }
}
