package com.example.mobile_project.detector;

import com.example.mobile_project.model.DetectedData;
import java.util.List;

public interface Detector {
    void detect(List<DetectedData> dataList);
}
