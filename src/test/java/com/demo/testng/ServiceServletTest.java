package com.demo.testng;

import com.demo.model.MedicalService;
import com.demo.model.User;
import com.demo.service.ClinicService;
import com.demo.servlet.ServiceServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;

public class ServiceServletTest {

    @Mock
    private ClinicService clinicService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private HttpSession session;

    @Mock
    private RequestDispatcher dispatcher;

    private AutoCloseable mocks;
    private ServiceServlet servlet;

    @BeforeMethod
    public void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        servlet = new ServiceServlet(clinicService);
        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher("/WEB-INF/views/services.jsp")).thenReturn(dispatcher);
    }

    @AfterMethod
    public void tearDown() throws Exception {
        mocks.close();
    }

    private void mockAuthenticatedUser() {
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(mock(User.class));
    }

    @Test(groups = "smoke")
    public void doGetUnauthenticatedRedirectsToLogin() throws Exception {
        when(request.getSession(false)).thenReturn(null);

        servlet.doGet(request, response);

        verify(response).sendRedirect("/login");
        verify(clinicService, never()).findAll();
        verify(dispatcher, never()).forward(request, response);
    }

    @Test(groups = "smoke")
    public void doGetAuthenticatedLoadsAllOrFilteredServicesAndForwards() throws Exception {
        mockAuthenticatedUser();
        List<MedicalService> all = Collections.singletonList(
                new MedicalService(1, "K101", "Khám nội", 200_000, 20, "Nội khoa"));
        when(request.getParameter("keyword")).thenReturn(null);
        when(clinicService.findAll()).thenReturn(all);

        servlet.doGet(request, response);

        verify(request).setAttribute("services", all);
        verify(request).setAttribute("keyword", null);
        verify(dispatcher).forward(request, response);
    }

    @Test
    public void doPostUnauthenticatedShouldRedirectToLogin() throws Exception {
        when(request.getSession(false)).thenReturn(null);
        when(request.getParameter("fee")).thenReturn("200000");
        when(request.getParameter("quota")).thenReturn("20");

        servlet.doPost(request, response);

        verify(response).sendRedirect("/login");
        verifyNoInteractions(clinicService);
    }

    @Test
    public void doPostCreateValidServiceSetsSuccessAndForwards() throws Exception {
        when(request.getParameter("action")).thenReturn(null);
        when(request.getParameter("id")).thenReturn("");
        when(request.getParameter("code")).thenReturn("K105");
        when(request.getParameter("name")).thenReturn("Khám mắt");
        when(request.getParameter("department")).thenReturn("Mắt");
        when(request.getParameter("fee")).thenReturn("250000");
        when(request.getParameter("quota")).thenReturn("30");
        when(clinicService.findAll()).thenReturn(Collections.emptyList());

        servlet.doPost(request, response);

        verify(clinicService).create("K105", "Khám mắt", 250_000.0, 30, "Mắt");
        verify(request).setAttribute("success", "Thêm dịch vụ mới thành công");
        verify(dispatcher).forward(request, response);
    }

    @Test
    public void doPostInvalidNumberSetsErrorMessageAndForwards() throws Exception {
        when(request.getParameter("action")).thenReturn(null);
        when(request.getParameter("fee")).thenReturn("abc");
        when(request.getParameter("quota")).thenReturn("10");
        when(clinicService.findAll()).thenReturn(Collections.emptyList());

        servlet.doPost(request, response);

        verify(request).setAttribute("error", "Phí dịch vụ và định mức lượt phải là số hợp lệ");
        verify(dispatcher).forward(request, response);
    }

    @Test
    public void doPostDeleteServiceCallsDeleteAndSetsSuccess() throws Exception {
        when(request.getParameter("action")).thenReturn("delete");
        when(request.getParameter("id")).thenReturn("7");
        when(clinicService.findAll()).thenReturn(Collections.emptyList());

        servlet.doPost(request, response);

        verify(clinicService).delete(7);
        verify(request).setAttribute("success", "Đã xóa dịch vụ thành công");
        verify(dispatcher).forward(request, response);
    }
}