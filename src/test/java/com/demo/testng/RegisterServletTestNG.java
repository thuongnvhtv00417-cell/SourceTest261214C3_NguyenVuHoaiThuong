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

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class RegisterServletTestNG {

    @Mock private AuthService authService;
    @Mock private HttpServletRequest req;
    @Mock private HttpServletResponse resp;
    @Mock private RequestDispatcher dispatcher;

    private AutoCloseable mocks;
    private RegisterServlet servlet;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        servlet = new RegisterServlet(authService);
        when(req.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() throws Exception {
        mocks.close();
    }

    // TC_NG_06 - smoke
    @Test(groups = {"smoke", "regression"}, description = "TC_NG_06: POST /register hợp lệ -> thông báo success, forward login.jsp")
    public void tcNg06_doPostValid_showsSuccessAndForwardsToLogin() throws Exception {
        when(req.getParameter("username")).thenReturn("newuser01");
        when(req.getParameter("email")).thenReturn("newuser01@test.local");
        when(req.getParameter("password")).thenReturn("Abc12345");
        when(req.getParameter("confirmPassword")).thenReturn("Abc12345");

        servlet.doPost(req, resp);

        verify(authService).register("newuser01", "newuser01@test.local", "Abc12345", "Abc12345");
        verify(req).setAttribute(eq("success"), anyString());
        verify(req).getRequestDispatcher("/WEB-INF/views/login.jsp");
        verify(dispatcher).forward(req, resp);
    }

    // TC_NG_07 - regression
    @Test(groups = {"regression"}, description = "TC_NG_07: POST /register mật khẩu lỗi -> error, giữ lại username, forward register.jsp")
    public void tcNg07_doPostInvalidPassword_keepsUsernameAndShowsError() throws Exception {
        String message = "Mật khẩu phải từ 6–32 ký tự, không chứa khoảng trắng, có ít nhất 1 chữ cái và 1 chữ số";
        when(req.getParameter("username")).thenReturn("newuser01");
        when(req.getParameter("email")).thenReturn("newuser01@test.local");
        when(req.getParameter("password")).thenReturn("abc");
        when(req.getParameter("confirmPassword")).thenReturn("abc");
        when(authService.register("newuser01", "newuser01@test.local", "abc", "abc"))
                .thenThrow(new IllegalArgumentException(message));

        servlet.doPost(req, resp);

        verify(req).setAttribute("error", message);
        verify(req).setAttribute("username", "newuser01");
        verify(req).getRequestDispatcher("/WEB-INF/views/register.jsp");
        verify(dispatcher).forward(req, resp);
    }
}
