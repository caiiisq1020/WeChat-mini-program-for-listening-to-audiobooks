package com.atguigu.tingshu.album.service;

import com.atguigu.tingshu.vo.album.TrackMediaInfoVo;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

public interface VodService {

    Map<String, Object> uploadTrack(MultipartFile file);

    TrackMediaInfoVo getmediaInfoByFileId(String mediaFileId);

    /**
     * 根据媒体Id 删除数据
     * @param mediaFileId
     */
    void removeTrack(String mediaFileId);
}
