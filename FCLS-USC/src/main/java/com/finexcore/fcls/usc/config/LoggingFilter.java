//package com.finexcore.config;
//
//import java.io.IOException;
//import java.io.PrintWriter;
//import java.util.Arrays;
//import java.util.HashMap;
//import java.util.Map;
//
//import org.springframework.stereotype.Component;
//
//import jakarta.servlet.Filter;
//import jakarta.servlet.FilterChain;
//import jakarta.servlet.ServletException;
//import jakarta.servlet.ServletRequest;
//import jakarta.servlet.ServletResponse;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//
//@Component
//public class LoggingFilter implements Filter {
//
//	@Override
//	public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain)
//			throws IOException, ServletException {
//
//		HttpServletRequest httpRequest = (HttpServletRequest) servletRequest;
//		String requestURI = httpRequest.getRequestURI();
//		String queryString = httpRequest.getQueryString();
//		String clientIP = getClientIP(httpRequest);
//		String httpMethod = httpRequest.getMethod();
//		String entireEndPoint = requestURI + (queryString != null ? "?" + queryString : "");
//		log.info("Endpoint : " + requestURI);
//		log.info("Query Parameters : " + queryString);
//		log.info("Entire Endpoint : " + entireEndPoint);
//		log.info("Client IP : " + clientIP);
//		log.info("HTTP Method : " + httpMethod);
//
//		if (requestURI.equals("/user/login/")) {
//			HttpServletResponse httpResponse = (HttpServletResponse) servletResponse;
//			httpResponse.setStatus(HttpServletResponse.SC_FORBIDDEN);
//			String errorMessage = "Access denied";
//			httpResponse.setContentType("text/plain");
//			httpResponse.setCharacterEncoding("UTF-8");
//			try (PrintWriter writer = httpResponse.getWriter()) {
//				writer.write(errorMessage);
//			}
//			return;
//		}
//		
//		if (Arrays.asList("POST", "PUT").contains(httpRequest.getMethod())) {
//			CustomHttpRequestWrapper requestWrapper = new CustomHttpRequestWrapper(httpRequest);
//			String requestBody = requestWrapper.getBodyInStringFormat();
//			log.info("Request Body: " + requestBody);
//			requestWrapper.setAttribute("input", requestWrapper.getBodyInStringFormat());
//			filterChain.doFilter(requestWrapper, servletResponse);
//			return;
//		}
//		else {
//			filterChain.doFilter(servletRequest, servletResponse);
//		}
//		
//	}
//
//	private String getClientIP(HttpServletRequest request) {
//		String clientIP = request.getHeader("X-Forwarded-For");
//		if (clientIP == null) {
//			clientIP = request.getRemoteAddr();
//		}
//		return clientIP;
//	}
//
//	private static String extractUserIdFromQueryString(String queryString) {
//		if (queryString != null) {
//			String[] queryParams = queryString.split("&");
//			for (String param : queryParams) {
//				String[] keyValue = param.split("=");
//				if (keyValue.length == 2 && "userId".equals(keyValue[0])) {
//					return keyValue[1];
//				}
//			}
//		}
//		return null;
//	}
//
//	private static Map<String, String> extractUserIdAndRoleIdFromQueryString(String queryString) {
//		Map<String, String> result = new HashMap<>();
//
//		if (queryString != null) {
//			String[] queryParams = queryString.split("&");
//
//			for (String param : queryParams) {
//				String[] keyValue = param.split("=");
//
//				if (keyValue.length == 2) {
//					result.put(keyValue[0], keyValue[1]);
//				}
//			}
//		}
//
//		return result.isEmpty() ? null : result;
//	}
//	
////	@GetMapping("/scan-endpoints")
////	public List<Map<String, Object>> scanEndpoints() {
////		List<Map<String, Object>> endpoints = new ArrayList<>();
////
////		Map<RequestMappingInfo, HandlerMethod> handlerMethods = requestMappingHandlerMapping.getHandlerMethods();
////
////		for (Map.Entry<RequestMappingInfo, HandlerMethod> entry : handlerMethods.entrySet()) {
////			RequestMappingInfo mappingInfo = entry.getKey();
////			HandlerMethod handlerMethod = entry.getValue();
////
////			Class<?> controllerClass = handlerMethod.getBeanType();
////			if (controllerClass.isAnnotationPresent(RestController.class)) {
////				Map<String, Object> endpointInfo = new HashMap<>();
////				endpointInfo.put("Endpoint", mappingInfo.getPatternsCondition().getPatterns().iterator().next());
////				endpointInfo.put("Method Name", handlerMethod.getMethod().getName());
////				endpointInfo.put("Request Methods", mappingInfo.getMethodsCondition().getMethods());
////				endpointInfo.put("Return Type", handlerMethod.getMethod().getReturnType().getSimpleName());
////				endpoints.add(endpointInfo);
////			}
////		}
////
////		return endpoints;
////	}
//	
//}