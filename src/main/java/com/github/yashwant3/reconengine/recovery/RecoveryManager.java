package com.github.yashwant3.reconengine.recovery;

import com.github.yashwant3.reconengine.persistence.RunRepository;
import java.util.Optional;
public class RecoveryManager {
    public static Optional<String> findIncompleteRun(){
        return RunRepository.findRunningRunId();
    }
}
