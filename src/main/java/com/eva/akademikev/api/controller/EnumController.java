package com.eva.akademikev.api.controller;

import com.eva.akademikev.business.abstracts.EnumService;
import com.eva.akademikev.types.dtos.output.AcademicTrackTypeOutput;
import com.eva.akademikev.utilities.result.DataResult;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static com.eva.akademikev.config.RestApis.*;

@RestController
@RequestMapping(ENUM)
@RequiredArgsConstructor
public class EnumController {
    private final EnumService enumService;

    @GetMapping(GET_MEETING_TYPE)
    public ResponseEntity<?> getMeetingType(){
        return ResponseEntity.ok(enumService.getMeetingType());
    }
    @GetMapping(GET_CLASS_TYPE)
    public ResponseEntity<?> getClassType() { return ResponseEntity.ok(enumService.getClassType());}
    @GetMapping(GET_ACADEMIC_TRACK_TYPE)
    public ResponseEntity<DataResult<List<AcademicTrackTypeOutput>>> getAcademicTrackType() { return ResponseEntity.ok(enumService.getAcademicTrackType());}
}
