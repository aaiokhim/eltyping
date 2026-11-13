package ru.eltyping.core.speech;

public class TolkSmokeTest {

    public static void main(String[] args)
        throws InterruptedException {

        TolkSpeechService speech = new TolkSpeechService();

        speech.speak("Начинаем упражнение.", false);

        Thread.sleep(2000);

        speech.speak("Верно.", false);

        Thread.sleep(2000);

        speech.speak("Ошибка. Нажмите букву А.", true);

        Thread.sleep(3000);

        speech.close();
    }
}
