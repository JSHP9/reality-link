package kr.realitylink.mirror;

import kr.realitylink.ai.CameraService;
import kr.realitylink.common.ItemType;
import java.awt.image.BufferedImage;
import java.nio.file.Path;

// YOLO 탐지 결과를 MirrorDialog에 전달
interface ScanListener {
    void onResult(ItemType item);
}

public class MirrorScanner {
    private final CameraService camera = new CameraService();
    private final YoloClient yolo = new YoloClient();

    private ScanThread scanThread;
    private boolean attached;

    public MirrorScanner(Path unusedModel) { }

    // 스캐너 등록
    boolean attach() {
        if (attached)
            return false;

        attached = true;
        return true;
    }

    // 카메라 객체 반환
    CameraService camera() {
        return camera;
    }

    // YOLO 스레드 시작
    void scanYolo(BufferedImage frame, ScanListener listener) {

        if (scanThread != null && scanThread.isAlive()) {
            listener.onResult(null);
            return;
        }

        scanThread = new ScanThread(frame, listener);
        scanThread.start();
    }

    // 스캐너 종료 및 정리
    public void close() {
        if (scanThread != null)
            scanThread.interrupt();

        camera.stop();
        attached = false;
    }

    // YOLO 탐지용 스레드
    private class ScanThread extends Thread {

        private final BufferedImage frame;
        private final ScanListener listener;

        ScanThread(BufferedImage frame, ScanListener listener) {
            this.frame = frame;
            this.listener = listener;
        }

        @Override
        public void run() {
            try {
                ItemType item = yolo.detect(frame);
                listener.onResult(item); // MirrorDialog에 아이템 전달

            } catch (Exception e) {
            	listener.onResult(null);
            }
        }
    }
}
