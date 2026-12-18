package com.demo.testng;

import com.demo.servlet.LogoutServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;

public class LogoutServletTest {

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private HttpSession session;

    private AutoCloseable mocks;
    private LogoutServlet servlet;

    @BeforeMethod
    public void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        servlet = new LogoutServlet();
        when(request.getContextPath()).thenReturn("");
    }

    @AfterMethod
    public void tearDown() throws Exception {
        mocks.close();
    }

    @Test(groups = "smoke")
    public void doGetWhenSessionExistsInvalidatesAndRedirectsToLogin() throws Exception {
        when(request.getSession(false)).thenReturn(session);

        servlet.doGet(request, response);

        verify(session).invalidate();
        verify(response).sendRedirect("/login");
    }

    @Test
    public void doGetWhenSessionIsNullStillRedirectsToLogin() throws Exception {
        when(request.getSession(false)).thenReturn(null);

        servlet.doGet(request, response);

        verify(session, never()).invalidate();
        verify(response).sendRedirect("/login");
    }
}