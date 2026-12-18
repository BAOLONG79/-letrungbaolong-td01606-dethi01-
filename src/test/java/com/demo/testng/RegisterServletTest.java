package com.demo.testng;

import com.demo.service.AuthService;
import com.demo.servlet.RegisterServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;

public class RegisterServletTest {

    @Mock
    private AuthService authService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private RequestDispatcher dispatcher;

    private AutoCloseable mocks;
    private RegisterServlet servlet;

    @BeforeMethod
    public void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        servlet = new RegisterServlet(authService);
        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher("/WEB-INF/views/register.jsp")).thenReturn(dispatcher);
    }

    @AfterMethod
    public void tearDown() throws Exception {
        mocks.close();
    }

    @Test
    public void doGetForwardsToRegisterJsp() throws Exception {
        servlet.doGet(request, response);

        verify(dispatcher).forward(request, response);
        verify(response, never()).sendRedirect(anyString());
    }

    @Test(groups = "smoke")
    public void doPostValidInputRegistersAndRedirectsToLoginRegistered() throws Exception {
        when(request.getParameter("username")).thenReturn("bn_moi01");
        when(request.getParameter("email")).thenReturn("bn01@clinic.vn");
        when(request.getParameter("password")).thenReturn("Pass1234");
        when(request.getParameter("confirmPassword")).thenReturn("Pass1234");

        servlet.doPost(request, response);

        verify(authService).register("bn_moi01", "bn01@clinic.vn", "Pass1234", "Pass1234");
        verify(response).sendRedirect("/login?registered=true");
        verify(dispatcher, never()).forward(request, response);
    }

    @Test
    public void doPostInvalidInputForwardsWithErrorMessage() throws Exception {
        when(request.getParameter("username")).thenReturn("ab");
        when(request.getParameter("email")).thenReturn("bad-email");
        when(request.getParameter("password")).thenReturn("Pass1234");
        when(request.getParameter("confirmPassword")).thenReturn("Pass9999");
        doThrow(new IllegalArgumentException("Xác nhận mật khẩu không khớp"))
                .when(authService).register("ab", "bad-email", "Pass1234", "Pass9999");

        servlet.doPost(request, response);

        verify(request).setAttribute("error", "Xác nhận mật khẩu không khớp");
        verify(dispatcher).forward(request, response);
        verify(response, never()).sendRedirect(anyString());
    }
}