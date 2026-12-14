package com.demo.testng;

import com.demo.model.MovieShow;
import com.demo.model.User;
import com.demo.service.ShowService;
import com.demo.servlet.ShowServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class ShowServletTestNG {

    @Mock private ShowService showService;
    @Mock private HttpServletRequest req;
    @Mock private HttpServletResponse resp;
    @Mock private HttpSession session;
    @Mock private RequestDispatcher dispatcher;

    private AutoCloseable mocks;
    private ShowServlet servlet;
    private final User admin = new User(1, "admin", "admin@cinema.local", "Admin123", "ADMIN", true);

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        servlet = new ShowServlet(showService);
        when(req.getContextPath()).thenReturn("");
        when(req.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() throws Exception {
        mocks.close();
    }

    // TC_NG_09 - smoke
    @Test(groups = {"smoke", "regression"}, description = "TC_NG_09: GET /shows chưa đăng nhập -> redirect /login, không đọc dữ liệu (BR-SHOW-01)")
    public void tcNg09_doGetNotLoggedIn_redirectsWithoutReading() throws Exception {
        when(req.getSession(false)).thenReturn(null);

        servlet.doGet(req, resp);

        verify(resp).sendRedirect("/login");
        verify(showService, never()).findAll();
        verify(showService, never()).search(anyString());
    }

    // TC_NG_10 - regression
    @Test(groups = {"regression"}, description = "TC_NG_10: GET /shows?keyword=dune đã đăng nhập -> gọi search và forward shows.jsp")
    public void tcNg10_doGetWithKeyword_callsSearch() throws Exception {
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(admin);
        when(req.getParameter("keyword")).thenReturn("dune");
        List<MovieShow> result = List.of(new MovieShow(2, "MV-002", "Dune Part Two", 120000, 85, "Sci-Fi"));
        when(showService.search("dune")).thenReturn(result);

        servlet.doGet(req, resp);

        verify(showService).search("dune");
        verify(req).setAttribute("shows", result);
        verify(dispatcher).forward(req, resp);
    }

    // TC_NG_11 - regression
    @Test(groups = {"regression"}, description = "TC_NG_11: POST /shows giá vé không phải số -> error, không gọi create")
    public void tcNg11_doPostInvalidNumber_showsErrorWithoutCreate() throws Exception {
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(admin);
        when(req.getParameter("action")).thenReturn("save");
        when(req.getParameter("id")).thenReturn("");
        when(req.getParameter("code")).thenReturn("MV-100");
        when(req.getParameter("title")).thenReturn("Test Movie");
        when(req.getParameter("ticketPrice")).thenReturn("abc");
        when(req.getParameter("seats")).thenReturn("10");
        when(req.getParameter("genre")).thenReturn("Drama");

        servlet.doPost(req, resp);

        verify(req).setAttribute("error", "Giá vé và số ghế phải là số hợp lệ");
        verify(showService, never()).create(anyString(), anyString(), anyDouble(), anyInt(), anyString());
        verify(dispatcher).forward(req, resp);
    }
}
