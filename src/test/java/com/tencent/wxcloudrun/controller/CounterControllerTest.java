package com.tencent.wxcloudrun.controller;

import com.tencent.wxcloudrun.dto.CounterRequest;
import com.tencent.wxcloudrun.service.CounterService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CounterControllerTest {

  @Test
  void rejectsUnknownActionWithMatchingHttpAndEnvelopeCodes() {
    CounterService service = mock(CounterService.class);
    when(service.getCounter(1)).thenReturn(Optional.empty());
    CounterController controller = new CounterController(service);
    CounterRequest request = new CounterRequest();
    request.setAction("unknown");

    ResponseEntity<?> response = controller.create(request);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    assertEquals(400, ((com.tencent.wxcloudrun.config.ApiResponse) response.getBody()).getCode());
    verify(service, never()).getCounter(1);
  }
}
