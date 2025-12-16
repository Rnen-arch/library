package com.library;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import java.io.IOException;

// 创建EncodingFilter.java
@WebFilter("/*")
public class EncodingFilter implements Filter {
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        chain.doFilter(request, response);
    }
}