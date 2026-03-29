/**
 * 移动端适配JavaScript
 * 提供触摸手势、响应式处理、性能优化等功能
 */

class MobileAdaptive {
    constructor() {
        this.init();
    }

    init() {
        this.detectDevice();
        this.setupTouchGestures();
        this.setupResponsiveHandlers();
        this.setupPerformanceOptimizations();
        this.setupQuickActions();
        this.setupOfflineSupport();
    }

    /**
     * 检测设备类型
     */
    detectDevice() {
        const userAgent = navigator.userAgent;
        const isMobile = /Android|webOS|iPhone|iPad|iPod|BlackBerry|IEMobile|Opera Mini/i.test(userAgent);
        const isTablet = /iPad|Android(?!.*Mobile)/i.test(userAgent);
        const isIOS = /iPad|iPhone|iPod/.test(userAgent);
        const isAndroid = /Android/.test(userAgent);

        document.body.classList.toggle('mobile', isMobile);
        document.body.classList.toggle('tablet', isTablet);
        document.body.classList.toggle('ios', isIOS);
        document.body.classList.toggle('android', isAndroid);

        // 设置视口
        this.setViewport(isMobile);
    }

    /**
     * 设置视口
     */
    setViewport(isMobile) {
        let viewport = document.querySelector('meta[name="viewport"]');
        if (!viewport) {
            viewport = document.createElement('meta');
            viewport.name = 'viewport';
            document.head.appendChild(viewport);
        }

        if (isMobile) {
            viewport.content = 'width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no';
        } else {
            viewport.content = 'width=device-width, initial-scale=1.0';
        }
    }

    /**
     * 设置触摸手势
     */
    setupTouchGestures() {
        // 左滑返回
        this.setupSwipeBack();
        
        // 下拉刷新
        this.setupPullToRefresh();
        
        // 侧滑菜单
        this.setupSideMenu();
        
        // 长按操作
        this.setupLongPress();
        
        // 双击缩放
        this.setupDoubleTap();
    }

    /**
     * 设置左滑返回手势
     */
    setupSwipeBack() {
        let startX = 0;
        let startY = 0;
        let isSwipeBack = false;

        document.addEventListener('touchstart', (e) => {
            startX = e.touches[0].clientX;
            startY = e.touches[0].clientY;
            isSwipeBack = false;
        });

        document.addEventListener('touchmove', (e) => {
            if (!startX || !startY) return;

            const currentX = e.touches[0].clientX;
            const currentY = e.touches[0].clientY;
            const diffX = startX - currentX;
            const diffY = Math.abs(startY - currentY);

            // 水平滑动且垂直偏移小于30px
            if (diffX > 50 && diffY < 30) {
                isSwipeBack = true;
                e.preventDefault();
            }
        });

        document.addEventListener('touchend', (e) => {
            if (isSwipeBack) {
                this.handleSwipeBack();
            }
            startX = 0;
            startY = 0;
        });
    }

    /**
     * 设置下拉刷新
     */
    setupPullToRefresh() {
        let startY = 0;
        let isPulling = false;

        document.addEventListener('touchstart', (e) => {
            if (window.scrollY === 0) {
                startY = e.touches[0].clientY;
            }
        });

        document.addEventListener('touchmove', (e) => {
            if (!startY || window.scrollY > 0) return;

            const currentY = e.touches[0].clientY;
            const diffY = currentY - startY;

            if (diffY > 100 && !isPulling) {
                isPulling = true;
                this.showPullToRefreshIndicator();
            }
        });

        document.addEventListener('touchend', () => {
            if (isPulling) {
                this.handlePullToRefresh();
                isPulling = false;
            }
            startY = 0;
        });
    }

    /**
     * 设置侧滑菜单
     */
    setupSideMenu() {
        let startX = 0;
        let isSideMenu = false;

        document.addEventListener('touchstart', (e) => {
            startX = e.touches[0].clientX;
            isSideMenu = false;
        });

        document.addEventListener('touchmove', (e) => {
            if (!startX) return;

            const currentX = e.touches[0].clientX;
            const diffX = currentX - startX;

            // 从左边缘向右滑动
            if (diffX > 50 && startX < 50) {
                isSideMenu = true;
                e.preventDefault();
                this.openSideMenu();
            }
        });

        document.addEventListener('touchend', () => {
            if (isSideMenu) {
                setTimeout(() => this.closeSideMenu(), 300);
            }
            startX = 0;
        });
    }

    /**
     * 设置长按操作
     */
    setupLongPress() {
        let pressTimer;

        document.addEventListener('touchstart', (e) => {
            pressTimer = setTimeout(() => {
                this.handleLongPress(e.target);
            }, 500);
        });

        document.addEventListener('touchend', () => {
            clearTimeout(pressTimer);
        });

        document.addEventListener('touchmove', () => {
            clearTimeout(pressTimer);
        });
    }

    /**
     * 设置双击缩放
     */
    setupDoubleTap() {
        let lastTap = 0;

        document.addEventListener('touchend', (e) => {
            const currentTime = new Date().getTime();
            const tapLength = currentTime - lastTap;

            if (tapLength < 500 && tapLength > 0) {
                this.handleDoubleTap(e.target);
            }

            lastTap = currentTime;
        });
    }

    /**
     * 设置响应式处理
     */
    setupResponsiveHandlers() {
        // 监听屏幕旋转
        this.setupOrientationChange();
        
        // 监听窗口大小变化
        this.setupResizeHandler();
        
        // 优化表格显示
        this.optimizeTableDisplay();
        
        // 优化图片显示
        this.optimizeImageDisplay();
    }

    /**
     * 设置屏幕旋转处理
     */
    setupOrientationChange() {
        window.addEventListener('orientationchange', () => {
            setTimeout(() => {
                this.handleOrientationChange();
            }, 100);
        });
    }

    /**
     * 设置窗口大小变化处理
     */
    setupResizeHandler() {
        let resizeTimer;
        
        window.addEventListener('resize', () => {
            clearTimeout(resizeTimer);
            resizeTimer = setTimeout(() => {
                this.handleResize();
            }, 250);
        });
    }

    /**
     * 优化表格显示
     */
    optimizeTableDisplay() {
        const tables = document.querySelectorAll('.table');
        
        tables.forEach(table => {
            if (this.isMobile()) {
                // 添加水平滚动
                table.classList.add('table-responsive');
                
                // 优化表头
                const thead = table.querySelector('thead');
                if (thead) {
                    thead.style.position = 'sticky';
                    thead.style.top = '0';
                    thead.style.zIndex = '10';
                }
            }
        });
    }

    /**
     * 优化图片显示
     */
    optimizeImageDisplay() {
        const images = document.querySelectorAll('img');
        
        images.forEach(img => {
            // 懒加载
            img.loading = 'lazy';
            
            // 响应式图片
            if (this.isMobile()) {
                img.style.maxWidth = '100%';
                img.style.height = 'auto';
            }
        });
    }

    /**
     * 设置性能优化
     */
    setupPerformanceOptimizations() {
        // 防抖处理
        this.setupDebounce();
        
        // 节流处理
        this.setupThrottle();
        
        // 虚拟滚动
        this.setupVirtualScroll();
        
        // 缓存优化
        this.setupCacheOptimization();
    }

    /**
     * 设置防抖处理
     */
    setupDebounce() {
        const inputs = document.querySelectorAll('input, textarea');
        
        inputs.forEach(input => {
            let debounceTimer;
            
            input.addEventListener('input', (e) => {
                clearTimeout(debounceTimer);
                debounceTimer = setTimeout(() => {
                    this.handleInputDebounce(e.target);
                }, 300);
            });
        });
    }

    /**
     * 设置节流处理
     */
    setupThrottle() {
        let scrollTimer;
        
        window.addEventListener('scroll', () => {
            if (!scrollTimer) {
                scrollTimer = setTimeout(() => {
                    this.handleScrollThrottle();
                    scrollTimer = null;
                }, 100);
            }
        });
    }

    /**
     * 设置虚拟滚动
     */
    setupVirtualScroll() {
        const lists = document.querySelectorAll('.virtual-list');
        
        lists.forEach(list => {
            if (list.children.length > 50) {
                this.createVirtualScroll(list);
            }
        });
    }

    /**
     * 设置缓存优化
     */
    setupCacheOptimization() {
        // 预加载关键资源
        this.preloadCriticalResources();
        
        // Service Worker 注册
        this.registerServiceWorker();
    }

    /**
     * 设置快捷操作
     */
    setupQuickActions() {
        // 创建快捷操作按钮
        this.createQuickActionButtons();
        
        // 设置一键操作
        this.setupOneClickActions();
        
        // 设置语音操作
        this.setupVoiceCommands();
    }

    /**
     * 创建快捷操作按钮
     */
    createQuickActionButtons() {
        if (!this.isMobile()) return;

        const quickActions = document.createElement('div');
        quickActions.className = 'quick-actions';
        quickActions.innerHTML = `
            <button class="quick-action-btn" onclick="mobileAdaptive.quickReservation()">📅</button>
            <button class="quick-action-btn" onclick="mobileAdaptive.quickDeviceControl()">🔧</button>
            <button class="quick-action-btn" onclick="mobileAdaptive.quickNotification()">🔔</button>
            <button class="quick-action-btn" onclick="mobileAdaptive.scrollToTop()">⬆️</button>
        `;

        document.body.appendChild(quickActions);
    }

    /**
     * 设置一键操作
     */
    setupOneClickActions() {
        // 一键预约
        this.setupOneClickReservation();
        
        // 一键签到
        this.setupOneClickCheckIn();
        
        // 一键控制所有设备
        this.setupOneClickDeviceControl();
    }

    /**
     * 设置语音操作
     */
    setupVoiceCommands() {
        if ('webkitSpeechRecognition' in window || 'SpeechRecognition' in window) {
            this.initializeVoiceRecognition();
        }
    }

    /**
     * 设置离线支持
     */
    setupOfflineSupport() {
        // 监听网络状态
        this.setupNetworkStatus();
        
        // 离线缓存
        this.setupOfflineCache();
        
        // 离线提示
        this.setupOfflineIndicator();
    }

    /**
     * 处理左滑返回
     */
    handleSwipeBack() {
        if (window.history.length > 1) {
            window.history.back();
        }
    }

    /**
     * 处理下拉刷新
     */
    handlePullToRefresh() {
        this.showPullToRefreshIndicator();
        setTimeout(() => {
            window.location.reload();
        }, 1000);
    }

    /**
     * 处理长按
     */
    handleLongPress(element) {
        // 显示上下文菜单
        this.showContextMenu(element);
        
        // 添加振动反馈
        if (navigator.vibrate) {
            navigator.vibrate(50);
        }
    }

    /**
     * 处理双击
     */
    handleDoubleTap(element) {
        // 双击缩放
        if (element.tagName === 'IMG') {
            this.toggleImageZoom(element);
        }
    }

    /**
     * 处理屏幕旋转
     */
    handleOrientationChange() {
        // 重新计算布局
        this.recalculateLayout();
        
        // 调整字体大小
        this.adjustFontSize();
    }

    /**
     * 处理窗口大小变化
     */
    handleResize() {
        this.recalculateLayout();
        this.adjustResponsiveElements();
    }

    /**
     * 工具方法
     */
    isMobile() {
        return document.body.classList.contains('mobile');
    }

    isTablet() {
        return document.body.classList.contains('tablet');
    }

    showPullToRefreshIndicator() {
        let indicator = document.querySelector('.pull-to-refresh');
        if (!indicator) {
            indicator = document.createElement('div');
            indicator.className = 'pull-to-refresh';
            indicator.innerHTML = '🔄 下拉刷新';
            indicator.style.cssText = `
                position: fixed;
                top: -50px;
                left: 50%;
                transform: translateX(-50%);
                background: rgba(0,0,0,0.8);
                color: white;
                padding: 10px 20px;
                border-radius: 20px;
                z-index: 9999;
                transition: top 0.3s ease;
            `;
            document.body.appendChild(indicator);
        }
        
        indicator.style.top = '50px';
    }

    hidePullToRefreshIndicator() {
        const indicator = document.querySelector('.pull-to-refresh');
        if (indicator) {
            indicator.style.top = '-50px';
        }
    }

    openSideMenu() {
        // 实现侧滑菜单打开逻辑
        console.log('Opening side menu');
    }

    closeSideMenu() {
        // 实现侧滑菜单关闭逻辑
        console.log('Closing side menu');
    }

    showContextMenu(element) {
        // 显示上下文菜单
        console.log('Showing context menu for:', element);
    }

    toggleImageZoom(img) {
        // 切换图片缩放
        if (img.style.transform === 'scale(2)') {
            img.style.transform = 'scale(1)';
        } else {
            img.style.transform = 'scale(2)';
        }
    }

    recalculateLayout() {
        // 重新计算布局
        console.log('Recalculating layout');
    }

    adjustFontSize() {
        // 调整字体大小
        const isLandscape = window.innerWidth > window.innerHeight;
        if (isLandscape) {
            document.body.style.fontSize = '14px';
        } else {
            document.body.style.fontSize = '16px';
        }
    }

    adjustResponsiveElements() {
        // 调整响应式元素
        console.log('Adjusting responsive elements');
    }

    // 快捷操作方法
    quickReservation() {
        window.location.href = '/reservation/create';
    }

    quickDeviceControl() {
        window.location.href = '/device/control';
    }

    quickNotification() {
        window.location.href = '/notification';
    }

    scrollToTop() {
        window.scrollTo({ top: 0, behavior: 'smooth' });
    }

    // 其他方法的实现...
    handleInputDebounce(input) {
        console.log('Debounced input:', input.value);
    }

    handleScrollThrottle() {
        console.log('Throttled scroll');
    }

    createVirtualScroll(list) {
        // 实现虚拟滚动
        console.log('Creating virtual scroll for:', list);
    }

    preloadCriticalResources() {
        // 预加载关键资源
        console.log('Preloading critical resources');
    }

    registerServiceWorker() {
        // 注册 Service Worker
        if ('serviceWorker' in navigator) {
            navigator.serviceWorker.register('/sw.js');
        }
    }

    setupOneClickReservation() {
        console.log('Setting up one-click reservation');
    }

    setupOneClickCheckIn() {
        console.log('Setting up one-click check-in');
    }

    setupOneClickDeviceControl() {
        console.log('Setting up one-click device control');
    }

    initializeVoiceRecognition() {
        console.log('Initializing voice recognition');
    }

    setupNetworkStatus() {
        window.addEventListener('online', () => {
            this.showNetworkStatus('online');
        });

        window.addEventListener('offline', () => {
            this.showNetworkStatus('offline');
        });
    }

    setupOfflineCache() {
        console.log('Setting up offline cache');
    }

    setupOfflineIndicator() {
        console.log('Setting up offline indicator');
    }

    showNetworkStatus(status) {
        const indicator = document.querySelector('.network-status');
        if (indicator) {
            indicator.textContent = status === 'online' ? '🟢' : '🔴';
        }
    }
}

// 初始化移动端适配
const mobileAdaptive = new MobileAdaptive();

// 导出给全局使用
window.mobileAdaptive = mobileAdaptive;
