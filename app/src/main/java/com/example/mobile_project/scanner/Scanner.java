package com.example.mobile_project.scanner;

import com.example.mobile_project.model.DetectedData;
import java.util.List;

public interface Scanner {
    List<DetectedData> scan();
}
