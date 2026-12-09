package com.masud.uniqueisland.face;
import com.masud.uniqueisland.face.IFaceEvents;

interface IFaceSource {
    void start(IFaceEvents events, int userId, int systemUiUid) = 0;
    void stop() = 1;
    void destroy() = 16777114;
}
