package com.tencent.wxcloudrun.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MiniProgramIdentityFilterTest {

  @Test
  void rejectsBusinessRequestWithoutInjectedOpenId() throws Exception {
    MiniProgramIdentityFilter filter = new MiniProgramIdentityFilter(new ObjectMapper(), "");
    MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/recipes");
    MockHttpServletResponse response = new MockHttpServletResponse();

    filter.doFilter(request, response, new MockFilterChain());

    assertEquals(401, response.getStatus());
    assertEquals(401, new ObjectMapper().readTree(response.getContentAsString()).get("code").asInt());
  }

  @Test
  void usesConfiguredLocalIdentityWhenGatewayHeaderIsMissing() throws Exception {
    MiniProgramIdentityFilter filter = new MiniProgramIdentityFilter(new ObjectMapper(), "local-test-user");
    MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/recipes");
    MockHttpServletResponse response = new MockHttpServletResponse();

    filter.doFilter(request, response, new MockFilterChain());

    assertEquals("local-test-user", request.getAttribute(MiniProgramIdentityFilter.OPENID_ATTRIBUTE));
  }

  @Test
  void exposesOnlyGatewayHeaderAsUserIdentity() throws Exception {
    MiniProgramIdentityFilter filter = new MiniProgramIdentityFilter(new ObjectMapper(), "");
    MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/recipes");
    request.addHeader("X-WX-OPENID", "  gateway-user  ");
    MockHttpServletResponse response = new MockHttpServletResponse();

    filter.doFilter(request, response, new MockFilterChain());

    assertEquals("gateway-user", request.getAttribute(MiniProgramIdentityFilter.OPENID_ATTRIBUTE));
  }
}
