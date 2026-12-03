package org.vaadin.demo.views;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.ComponentUtil;
import com.vaadin.flow.component.HasElement;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Footer;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Header;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.SvgIcon;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.splitlayout.SplitLayout;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.AfterNavigationEvent;
import com.vaadin.flow.router.AfterNavigationObserver;
import com.vaadin.flow.router.Layout;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.server.menu.MenuConfiguration;
import com.vaadin.flow.server.menu.MenuEntry;
import org.vaadin.demo.views.shared.sourcecode.HasSourceCode;
import org.vaadin.demo.views.shared.sourcecode.SourceCodePanel;
import com.vaadin.flow.shared.Registration;
import org.vaadin.lineawesome.LineAwesomeIconUrl;

import java.util.List;

/**
 * The main view is a top-level placeholder for other views.
 */
@Layout
@AnonymousAllowed
public class MainLayout extends AppLayout implements AfterNavigationObserver {

    private H1 viewTitle;

    /**
     * The content area: the current view, and — for views with {@link HasSourceCode} — its source code,
     * which slides in from the right when the code button on the right edge is clicked. The width is
     * adjustable with the splitter. See source-code.css.
     */
    private final Div viewArea = new Div();
    private final SourceCodePanel sourcePanel = new SourceCodePanel(this::closeSourceAndShowMenu);
    private final SplitLayout split = new SplitLayout(viewArea, sourcePanel);
    private final Button sourceButton = new Button(new SvgIcon(LineAwesomeIconUrl.CODE_SOLID), _ -> openSource());
    /** Width of the source panel in percent, kept when the user drags the splitter. */
    private double sourceWidth = 50;
    private HasElement currentView;
    private Registration sourceChangedRegistration;

    public MainLayout() {
        setPrimarySection(Section.DRAWER);
        addDrawerContent();
        addHeaderContent();

        viewArea.addClassName("view-area");
        split.addClassName("content-split");
        split.addSplitterDragEndListener(_ -> sourceWidth = 100 - split.getSplitterPosition());
        sourceButton.addClassName("source-button");
        sourceButton.addThemeVariants(ButtonVariant.TERTIARY);
        sourceButton.setAriaLabel("Show source code");
        sourceButton.setTooltipText("Show source code");
        closeSource();
        var contentArea = new Div(split, sourceButton);
        contentArea.addClassName("content-area");
        setContent(contentArea);
        // The source code belongs to the closed-menu presentation mode: opening the menu closes it.
        getElement().addPropertyChangeListener("drawerOpened", "drawer-opened-changed", _ -> {
            if (isDrawerOpened()) {
                closeSource();
            }
        });

        setDrawerOpened(true);
    }

    private void addHeaderContent() {
        var toggle = new DrawerToggle();
        toggle.setAriaLabel("Menu toggle");

        viewTitle = new H1();
        viewTitle.getStyle().set("font-size", "var(--aura-font-size-l)").set("margin", "0");

        addToNavbar(true, toggle, viewTitle);
    }

    private void addDrawerContent() {
        var appName = new Span("Vaadin JUG Demo");
        appName.getStyle().set("font-weight", "600").set("font-size", "var(--aura-font-size-l)");
        var header = new Header(appName);

        var scroller = new Scroller(createNavigation());

        addToDrawer(header, scroller, createFooter());
    }

    private SideNav createNavigation() {
        var nav = new SideNav();
        // The tree nests views under their logical route parent, e.g. /ai-ui/form-filler under /ai-ui.
        MenuConfiguration.getMenuEntriesTree().forEach(entry -> nav.addItem(toItem(entry)));
        return nav;
    }

    private SideNavItem toItem(MenuEntry entry) {
        var item = entry.icon() != null
                ? new SideNavItem(entry.title(), entry.path(), new SvgIcon(entry.icon()))
                : new SideNavItem(entry.title(), entry.path());
        entry.children().forEach(child -> item.addItem(toItem(child)));
        // Views with tabs put the tab into the URL (/customer-list/lazy): keep their item highlighted.
        // Only leaves, so a group entry (/ai-ui) is not highlighted along with its sub-views.
        item.setMatchNested(entry.children().isEmpty());
        return item;
    }

    private Footer createFooter() {
        var layout = new Footer();

        return layout;
    }

    @Override
    public void showRouterLayoutContent(HasElement content) {
        currentView = content;
        viewArea.getElement().removeAllChildren();
        viewArea.getElement().appendChild(content.getElement());
        if (sourceChangedRegistration != null) {
            sourceChangedRegistration.remove();
            sourceChangedRegistration = null;
        }
        if (content instanceof HasSourceCode && content instanceof Component view) {
            sourceChangedRegistration = ComponentUtil.addListener(view, HasSourceCode.SourceChangedEvent.class,
                    _ -> updateSource(content));
        }
        updateSource(content);
        closeSource();
    }

    private void updateSource(HasElement content) {
        var sourceClasses = content instanceof HasSourceCode view ? view.sourceClasses() : List.<Class<?>>of();
        sourcePanel.show(sourceClasses);
        sourceButton.setVisible(!sourceClasses.isEmpty());
        sourceButton.setClassName("source-button--always",
                content instanceof HasSourceCode view && view.sourceButtonAlwaysVisible());
        sourcePanel.scrollToFocus();
    }

    private void openSource() {
        // Source and side menu take turns (the menu listener above closes the source again).
        setDrawerOpened(false);
        split.setSplitterPosition(100 - sourceWidth);
        split.removeClassName("content-split--closed");
        sourceButton.addClassName("source-button--hidden");
        sourcePanel.scrollToFocus();
    }

    /** The panel's close button: in the always-visible mode the side menu comes back. */
    private void closeSourceAndShowMenu() {
        closeSource();
        if (currentView instanceof HasSourceCode view && view.sourceButtonAlwaysVisible()) {
            setDrawerOpened(true);
        }
    }

    private void closeSource() {
        split.setSplitterPosition(100);
        split.addClassName("content-split--closed");
        sourceButton.removeClassName("source-button--hidden");
    }

    @Override
    public void removeRouterLayoutContent(HasElement oldContent) {
        viewArea.getElement().removeAllChildren();
    }

    @Override
    public void afterNavigation(AfterNavigationEvent event) {
        viewTitle.setText(getCurrentPageTitle());
    }

    private String getCurrentPageTitle() {
        return currentView instanceof Component view
                ? MenuConfiguration.getPageHeader(view).orElse("") : "";
    }
}
