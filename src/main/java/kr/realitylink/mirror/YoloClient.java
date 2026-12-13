package kr.realitylink.mirror;

import kr.realitylink.common.ItemType;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;

// YOLO로 분석 후 아이템으로 변환
class YoloClient {

    // python 프로젝트 폴더
    private final File folder = new File("REALITY-LINK-YOLO").getAbsoluteFile();

    ItemType detect(BufferedImage frame) {

        // python 실행 파일 및 모델 경로 설정
    	File python = new File(folder, ".venv/Scripts/python.exe");
        File model = new File(folder, "yolov8s.pt");
        File script = new File(folder, "detect_image.py");

        File input = new File(folder, "frame.png");
        File output = new File(folder, "result.txt");

        Process process = null;

        try {
            // 이미지를 PNG로 저장
            FileOutputStream imageOut = new FileOutputStream(input);
            ImageIO.write(frame, "png", imageOut);
            imageOut.close();

            // java에서 python 실행
            ProcessBuilder command = new ProcessBuilder(
                python.getPath(), "-X", "utf8",
                script.getPath(), input.getPath(), model.getPath()
            );

            command.directory(folder);
            command.redirectOutput(output);
            command.redirectError(ProcessBuilder.Redirect.INHERIT);

            process = command.start();

            // python 종료까지 대기
            if (process.waitFor() != 0)
                return null;

            // 탐지 결과 파일 읽기
            FileReader fileReader = new FileReader(output);
            BufferedReader reader = new BufferedReader(fileReader);

            String result = reader.readLine();
            reader.close();

            // 아이템 번호 정수 변환
            int classId = Integer.parseInt(result);
            return parseItem(classId);

        } catch (IOException e) {
            return null;

        } catch (InterruptedException e) {
            return null;

        } finally {
            // python 및 파일 정리
            if (process != null && process.isAlive())
                process.destroyForcibly();

            input.delete();
            output.delete();
        }
    }

    // YOLO 결과를 아이템으로 변환
    private ItemType parseItem(int classId) {
        if (classId == 41)
            return ItemType.CUP;

        if (classId == 67)
            return ItemType.PHONE;

        if (classId == 73)
            return ItemType.BOOK;

        if (classId == 76)
            return ItemType.SCISSORS;

        return null;
    }
}
