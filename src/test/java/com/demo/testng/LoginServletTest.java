package com.demo.testng;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.servlet.LoginServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;

public class LoginServletTest {

    @Mock
    private AuthService authService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private HttpSession session;

    @Mock
    private RequestDispatcher dispatcher;

    private AutoCloseable mocks;
    private LoginServlet servlet;

    @BeforeMethod
    public void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        servlet = new LoginServlet(authService);
        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(dispatcher);
    }

    @AfterMethod
    public void tearDown() throws Exception {
        mocks.close();
    }

    @Test(groups = "smoke")
    public void doGetWhenNotLoggedInForwardsToLoginJsp() throws Exception {
        when(request.getSession(false)).thenReturn(null);
        when(request.getParameter("registered")).thenReturn(null);

        servlet.doGet(request, response);

        verify(dispatcher).forward(request, response);
        verify(response, never()).sendRedirect(anyString());
    }

    @Test
    public void doGetWhenAlreadyLoggedInRedirectsToServices() throws Exception {
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(mock(User.class));

        servlet.doGet(request, response);

        verify(response).sendRedirect("/services");
        verify(dispatcher, never()).forward(request, response);
    }

    @Test(groups = "smoke")
    public void doPostValidCredentialsSetsSessionUserAndRedirectsToServices() throws Exception {
        User user = new User(1, "admin", "admin@clinic.vn", "Admin123", "ADMIN", true);
        when(request.getParameter("username")).thenReturn("admin");
        when(request.getParameter("password")).thenReturn("Admin123");
        when(authService.login("admin", "Admin123")).thenReturn(user);
        when(request.getSession(true)).thenReturn(session);

        servlet.doPost(request, response);

        verify(session).setAttribute("currentUser", user);
        verify(response).sendRedirect("/services");
    }

    @Test
    public void doPostInvalidCredentialsForwardsWithError() throws Exception {
        when(request.getParameter("username")).thenReturn("admin");
        when(request.getParameter("password")).thenReturn("wrong");
        when(authService.login("admin", "wrong")).thenReturn(null);

        servlet.doPost(request, response);

        verify(request).setAttribute("error", "Tên đăng nhập hoặc mật khẩu không đúng");
        verify(dispatcher).forward(request, response);
    }

    @Test
    public void doPostLockedAccountForwardsWithExceptionMessage() throws Exception {
        when(request.getParameter("username")).thenReturn("locked");
        when(request.getParameter("password")).thenReturn("Pass1234");
        when(authService.login("locked", "Pass1234"))
                .thenThrow(new IllegalStateException("Tài khoản đã bị khóa"));

        servlet.doPost(request, response);

        verify(request).setAttribute("error", "Tài khoản đã bị khóa");
        verify(dispatcher).forward(request, response);
    }
}