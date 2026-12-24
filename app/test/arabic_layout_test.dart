import 'package:flutter_test/flutter_test.dart';
import 'package:typewriter_keyboard/keyboard/keyboard_geometry.dart';

void main() {
  test('Arabic pages fill the same key slots and cover the alphabet', () {
    for (final cfg in [kArabicBase, kArabicShift]) {
      expect(cfg.r1.length, 10);
      expect(cfg.r2.length, 9);
      expect(cfg.r3.length, 7);
    }
    final all = [
      for (final cfg in [kArabicBase, kArabicShift]) ...[...cfg.r1, ...cfg.r2, ...cfg.r3],
    ].join();
    for (final letter in 'ابتثجحخدذرزسشصضطظعغفقكلمنهويءأإآئؤةى'.split('')) {
      expect(all.contains(letter), isTrue, reason: letter);
    }
  });

  test('English layout is unchanged', () {
    expect(layerConfigFor(KeyboardLayer.abc).r1.first, 'Q');
  });
}
