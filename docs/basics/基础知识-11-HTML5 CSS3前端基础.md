# 基础知识-11-HTML5 CSS3前端基础

> **适用人群**: 零基础小白,从零开始学习前端开发  
> **学习目标**: 掌握HTML5语义标签、CSS3样式技巧、Flexbox/Grid布局、响应式设计基础  
> **配套练习**: `frontend-practice/11-html-css-cases/` 目录下所有案例代码  
> **验证工具**: VSCode Live Server插件(右键HTML文件→Open with Live Server)  
> **学习时长**: 建议3-4天,每天练习2-3个案例

---

## 📚 本册知识结构

```mermaid
graph TD
    A[HTML5基础] --> A1[语法结构]
    A --> A2[语义标签]
    A --> A3[表单控件]
    A --> A4[多媒体标签]
    
    B[CSS3基础] --> B1[选择器体系]
    B --> B2[盒模型]
    B --> B3[文本样式]
    B --> B4[背景与边框]
    
    C[现代布局] --> C1[Flexbox弹性盒]
    C --> C2[Grid网格布局]
    C --> C3[响应式设计]
    
    D[实战案例] --> D1[商城首页布局]
    D --> D2[商品卡片样式]
    D --> D3[登录注册表单]
    D --> D4[导航栏设计]
    
    style A fill:#E6F3FF,stroke:#1890FF,color:#0050B3
    style B fill:#F6FFED,stroke:#52C41A,color:#389E0D
    style C fill:#FFF7E6,stroke:#FA8C16,color:#D46B08
    style D fill:#F9F0FF,stroke:#722ED1,color:#531DAB
```

---

## 🎯 学习路线设计

### 第一天:HTML5基础 + CSS3入门(案例01-02)
- **上午**: HTML5语法结构、语义标签(案例01-商城首页骨架)
- **下午**: CSS3选择器、盒模型(案例02-商品卡片样式)

### 第二天:CSS3进阶 + Flexbox布局(案例03-05)
- **上午**: 文本样式、背景边框、CSS3新特性(案例03-登录表单)
- **下午**: Flexbox弹性盒布局详解(案例04-导航栏设计、案例05-商品列表布局)

### 第三天:Grid布局 + 响应式设计(案例06-07)
- **上午**: Grid网格布局系统(案例06-商品网格展示)
- **下午**: 响应式设计基础(案例07-响应式商城首页)

### 第四天:综合实战 + 知识扩展(案例08-09)
- **上午**: 综合实战:完整商城首页(案例08)
- **下午**: HTML5表单进阶、多媒体标签、CSS3动画基础(案例09-高级表单)

---

## 第1章 HTML5基础语法

### 1.1 HTML5文档结构解析

#### 【核心概念】HTML5文档骨架
HTML5文档就像一个"房子的蓝图",定义了网页的基本结构。每个HTML文件都必须包含以下骨架:

```html
<!-- 案例01:HTML5文档基本骨架 -->
<!-- 文件路径:frontend-practice/11-html-css-cases/01-document-structure.html -->

<!DOCTYPE html>  
<!-- DOCTYPE声明:告诉浏览器这是HTML5文档 -->
<!-- 必须放在文档第一行,否则浏览器会按旧标准解析 -->

<html lang="zh-CN">  
<!-- html标签:整个网页的根元素,所有内容都在这个标签内 -->
<!-- lang="zh-CN":声明网页语言为简体中文,有利于搜索引擎和屏幕阅读器 -->
<!-- 如果是英文网站就用lang="en" -->

<head>  
<!-- head标签:网页的"大脑",存放元数据(不显示在页面上) -->
<!-- 这里配置网页标题、样式、脚本等信息 -->

    <meta charset="UTF-8">  
    <!-- meta标签:元数据标签,charset="UTF-8"声明字符编码 -->
    <!-- UTF-8支持中文、英文、日文等所有字符,避免乱码问题 -->
    <!-- 必须放在head标签最前面,否则可能出现乱码 -->

    <meta name="viewport" content="width=device-width, initial-scale=1.0">  
    <!-- viewport设置:控制移动端显示效果 -->
    <!-- width=device-width:网页宽度=设备宽度(自适应手机屏幕) -->
    <!-- initial-scale=1.0:初始缩放比例1倍(不放大不缩小) -->
    <!-- 没有这行,手机访问会显示PC版缩小的效果,用户体验差 -->

    <meta name="description" content="这是一个HTML5学习案例">  
    <!-- 网页描述:搜索引擎会显示这段文字作为简介 -->
    <!-- 影响SEO(搜索引擎优化),建议写简洁有吸引力的描述 -->

    <meta name="keywords" content="HTML5, CSS3, 前端学习">  
    <!-- 网页关键词:告诉搜索引擎这个网页的主题词 -->
    <!-- 多个关键词用逗号分隔,现代SEO中权重降低但仍有价值 -->

    <title>HTML5基础案例 - 商城首页</title>  
    <!-- title标签:网页标题,显示在浏览器标签页上 -->
    <!-- 也是搜索引擎最重要的排名因素之一 -->
    <!-- 建议:品牌名+页面功能,如"腾讯商城 - 馒头直播间热销商品" -->

</head>  
<!-- head结束标签 -->

<body>  
<!-- body标签:网页的"身体",存放所有可见内容 -->
<!-- 用户看到的所有文字、图片、视频都在这里 -->

    <h1>欢迎来到HTML5学习之旅</h1>  
    <!-- h1标签:一级标题,最重要的标题,一个页面通常只用一个h1 -->
    <!-- 搜索引擎认为h1的内容是网页主题 -->
    <!-- 字体最大最粗,用于页面主标题 -->

    <p>这是我的第一个HTML5页面!</p>  
    <!-- p标签:段落标签,用于包裹一段文字 -->
    <!-- 浏览器会在段落前后自动添加间距 -->
    <!-- 适合长文本内容,不适合短句或标题 -->

</body>  
<!-- body结束标签 -->

</html>  
<!-- html结束标签,整个文档结束 -->
```

#### 【小白避坑指南】
1. **DOCTYPE必须第一行**:如果不写DOCTYPE,浏览器会按"怪异模式"解析,可能导致布局错乱
2. **charset必须UTF-8**:如果不设置或设置错误,中文会显示乱码(如"馒头"变成"å¹²头")
3. **标签必须闭合**:每个开始标签`<head>`必须有结束标签`</head>`,否则页面结构混乱
4. **lang属性很重要**:影响搜索引擎判断语言,中文网站务必写`lang="zh-CN"`

---

### 1.2 HTML5语义标签详解

#### 【核心概念】什么是语义标签?
语义标签就是"有意义的标签",标签名本身就能说明内容的作用。例如:
- `<header>`表示页头(而不是用`<div class="header">`)
- `<nav>`表示导航(而不是用`<div class="nav">`)
- `<article>`表示文章内容(而不是用`<div class="article">)

#### 【为什么要用语义标签?】
1. **SEO优化**:搜索引擎更容易理解页面结构,提升排名
2. **代码可读性**:看到标签名就知道内容作用,维护更方便
3. **无障碍访问**:屏幕阅读器(盲人使用)能正确朗读页面结构
4. **未来扩展**:语义标签是HTML5核心特性,前端必学

#### 【HTML5常用语义标签速查表】
```html
<!-- 案例02:HTML5语义标签实战 - 商城首页骨架 -->
<!-- 文件路径:frontend-practice/11-html-css-cases/02-semantic-tags.html -->

<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>语义标签实战 - 商城首页</title>
</head>
<body>

    <!-- ========== 页头区域 ========== -->
    <header>  
    <!-- header标签:页头,包含Logo、搜索栏、登录按钮等 -->
    <!-- 一个页面可以有多个header,但通常只有一个全局页头 -->
    <!-- 注意:header≠heading(h1-h6),header是结构标签,h1是标题标签 -->

        <div class="logo">腾讯商城</div>  
        <!-- div标签:无语义的容器标签,用于分组或样式控制 -->
        <!-- 当没有合适的语义标签时才用div -->
        <!-- class="logo":定义类名,CSS可以通过类名设置样式 -->

        <nav>  
        <!-- nav标签:导航栏,存放主要导航链接 -->
        <!-- 只用于"主要导航",次要导航(如页脚链接)不需要nav -->
        <!-- 例如:顶部菜单、侧边栏目录、面包屑导航 -->

            <a href="#home">首页</a>  
            <!-- a标签:超链接标签,href属性指定跳转目标 -->
            <!-- href="#home":锚点链接,跳转到页内id="home"的元素 -->
            <!-- href="https://qq.com":外部链接,跳转到其他网站 -->
            <!-- href="product.html":内部链接,跳转到本项目其他页面 -->

            <a href="#products">商品</a>  
            <!-- 第二个导航链接 -->

            <a href="#cart">购物车</a>  
            <!-- 第三个导航链接 -->

        </nav>  
        <!-- nav结束标签 -->

        <form class="search-form">  
        <!-- form标签:表单容器,用于收集用户输入数据 -->
        <!-- 表单内的输入元素会一起提交到服务器 -->
        <!-- class="search-form":类名,方便CSS设置搜索框样式 -->

            <input type="search" placeholder="搜索商品">  
            <!-- input标签:输入框,type属性决定输入类型 -->
            <!-- type="search":搜索框,浏览器会显示搜索专用样式(如×清除按钮) -->
            <!-- placeholder="搜索商品":占位提示文字,输入框为空时显示 -->

            <button type="submit">搜索</button>  
            <!-- button标签:按钮,type="submit"表示提交按钮 -->
            <!-- 点击提交按钮会触发form提交,将输入数据发送到服务器 -->

        </form>  
        <!-- form结束标签 -->

    </header>  
    <!-- header结束标签 -->


    <!-- ========== 主内容区域 ========== -->
    <main>  
    <!-- main标签:网页的主要内容区域,每个页面只能有一个main -->
    <!-- 表示页面核心内容,不包括导航、页脚、侧边栏等辅助内容 -->
    <!-- 搜索引擎会优先抓取main中的内容 -->

        <section id="home">  
        <!-- section标签:章节区域,用于划分主题相关的内容块 -->
        <!-- id="home":元素唯一标识,可用于锚点链接或CSS/JS选择 -->
        <!-- section通常包含标题(h1-h6),表示一个独立主题 -->

            <h2>热门推荐</h2>  
            <!-- h2标签:二级标题,重要性仅次于h1 -->
            <!-- 一个页面可以有多个h2,用于各个区块标题 -->

            <article>  
            <!-- article标签:文章/独立内容块,内容可以独立发布或复用 -->
            <!-- 例如:新闻文章、博客帖子、商品卡片、用户评论 -->
            <!-- 商品卡片虽然是卡片,但也可以用article(因为可以独立展示) -->

                <h3>馒头直播间</h3>  
                <!-- h3标签:三级标题,用于子区块标题 -->
                <!-- article内通常有标题,用h3表示商品名称 -->

                <p>腾讯高管馒头直播分享AI产品实战经验...</p>  
                <!-- p标签:段落,商品简介 -->

            </article>  
            <!-- article结束标签 -->

        </section>  
        <!-- section结束标签 -->


        <section id="products">  
        <!-- 第二个section,商品列表区块 -->
        <!-- id="products":锚点标识,点击导航"商品"链接会跳转到这里 -->

            <h2>商品列表</h2>

            <!-- 商品列表内容会在CSS3章节详细实现 -->

        </section>

    </main>  
    <!-- main结束标签 -->


    <!-- ========== 侧边栏区域 ========== -->
    <aside>  
    <!-- aside标签:侧边栏/附属内容,与主内容相关但相对独立 -->
    <!-- 例如:侧边广告、相关推荐、作者介绍、标签云 -->
    <!-- 不要滥用aside,只有"附属内容"才用 -->

        <h2>热门分类</h2>

        <ul>  
        <!-- ul标签:无序列表,列表项前显示圆点或方块 -->
        <!-- 用于导航、菜单、标签列表等没有顺序要求的内容 -->

            <li><a href="#">数码产品</a></li>  
            <!-- li标签:列表项,必须放在ul或ol内 -->
            <!-- 内部可以放任何内容,这里放了超链接 -->

            <li><a href="#">服装鞋帽</a></li>  
            <!-- 第二个列表项 -->

            <li><a href="#">食品饮料</a></li>  
            <!-- 第三个列表项 -->

        </ul>  
        <!-- ul结束标签 -->

    </aside>  
    <!-- aside结束标签 -->


    <!-- ========== 页脚区域 ========== -->
    <footer>  
    <!-- footer标签:页脚,包含版权信息、联系方式、备案号等 -->
    <!-- 一个页面可以有多个footer(如article内的footer),但全局页脚只有一个 -->

        <p>© 2026 腾讯商城 版权所有</p>  
        <!-- ©:版权符号实体编码,浏览器会显示为© -->
        <!-- 实体编码格式:&符号名;,如&lt;表示<,&gt;表示> -->

        <address>  
        <!-- address标签:联系信息标签,用于作者/组织联系方式 -->
        <!-- 可以包含邮箱、电话、地址等信息 -->
        <!-- 注意:不是物理地址标签,而是"联系信息"标签 -->

            邮箱: <a href="mailto:service@qq.com">service@qq.com</a>  
            <!-- mailto:邮箱链接协议,点击会打开邮件客户端 -->

        </address>  
        <!-- address结束标签 -->

    </footer>  
    <!-- footer结束标签 -->

</body>
</html>
```

#### 【语义标签使用规则总结】
```html
<!-- 核心规则1:一个页面只有一个<main> -->
<body>
    <header>页头</header>           <!-- 全局页头 -->
    <main>主内容</main>             <!-- 唯一主内容区 -->
    <aside>侧边栏</aside>           <!-- 可选侧边栏 -->
    <footer>页脚</footer>           <!-- 全局页脚 -->
</body>

<!-- 核心规则2:<article>可独立存在,<section>需在上下文中 -->
<article>
    <!-- article内容可以单独发布到其他网站,如博客文章 -->
    <h2>文章标题</h2>
    <p>文章内容...</p>
</article>

<section>
    <!-- section是章节划分,不能独立存在,需在页面上下文中 -->
    <h2>章节标题</h2>
    <p>章节内容...</p>
</section>

<!-- 核心规则3:<nav>只用于主要导航 -->
<nav>
    <!-- 主要导航:顶部菜单、侧边栏目录 -->
    <a href="#">首页</a>
    <a href="#">商品</a>
</nav>

<!-- 次要导航不用nav,直接用div或ul -->
<div class="footer-links">
    <!-- 页脚链接是次要导航,不需要nav标签 -->
    <a href="#">隐私政策</a>
    <a href="#">用户协议</a>
</div>
```

---

### 1.3 HTML5表单基础

#### 【核心概念】表单的作用
表单是网页与用户交互的核心工具,用于:
- 用户登录注册(输入账号密码)
- 商品搜索(输入关键词)
- 订单提交(填写地址、选择商品)
- 用户反馈(填写建议)

#### 【表单核心元素速查】
```html
<!-- 案例03:登录表单实战 -->
<!-- 文件路径:frontend-practice/11-html-css-cases/03-login-form.html -->

<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>表单实战 - 用户登录</title>
</head>
<body>

    <main>
        <section class="login-section">
            <h2>用户登录</h2>

            <!-- ========== 登录表单 ========== -->
            <form action="/login" method="POST">  
            <!-- form标签:表单容器 -->
            <!-- action="/login":表单提交地址,数据会发送到/login接口 -->
            <!-- method="POST":提交方式,POST适合敏感数据(密码),GET适合查询 -->
            <!-- POST数据在请求体中传输,GET数据在URL中显示(不安全) -->

                <!-- 用户名输入 -->
                <div class="form-group">  
                <!-- div:无语义分组容器,用于包裹表单项方便样式控制 -->

                    <label for="username">用户名:</label>  
                    <!-- label标签:表单标签,for属性关联输入框id -->
                    <!-- for="username":点击label文字会自动聚焦id="username"的输入框 -->
                    <!-- 提升用户体验和无障碍访问 -->

                    <input 
                        type="text"  
                        <!-- type="text":普通文本输入框 -->

                        id="username"  
                        <!-- id="username":元素唯一标识 -->
                        <!-- 用于label关联和JavaScript操作 -->

                        name="username"  
                        <!-- name="username":表单数据名称 -->
                        <!-- 提交表单时,数据格式:username=用户输入内容 -->
                        <!-- 后端接收数据时用name字段名获取数据 -->

                        placeholder="请输入用户名"  
                        <!-- placeholder:占位提示文字 -->

                        required  
                        <!-- required:必填验证属性,不填写无法提交 -->
                        <!-- 浏览器会自动显示错误提示 -->

                        minlength="3"  
                        <!-- minlength="3":最小长度3字符 -->

                        maxlength="20"  
                        <!-- maxlength="20":最大长度20字符,超过无法输入 -->

                        autocomplete="username"  
                        <!-- autocomplete="username":浏览器自动填充历史用户名 -->
                        <!-- 提升用户体验,避免重复输入 -->

                    >  
                    <!-- input是自闭合标签,不需要</input> -->

                </div>

                <!-- 密码输入 -->
                <div class="form-group">
                    <label for="password">密码:</label>

                    <input 
                        type="password"  
                        <!-- type="password":密码框,输入内容显示为圆点●●● -->

                        id="password"
                        name="password"

                        placeholder="请输入密码(6-16位)"

                        required
                        minlength="6"
                        maxlength="16"

                        pattern="[a-zA-Z0-9]{6,16}"  
                        <!-- pattern:正则表达式验证 -->
                        <!-- [a-zA-Z0-9]{6,16}:只允许字母数字,长度6-16位 -->
                        <!-- 正则表达式在JavaScript章节详细讲解 -->

                    >
                </div>

                <!-- 记住登录 -->
                <div class="form-group">
                    <label>
                        <!-- label内包裹checkbox,不需要for属性 -->

                        <input 
                            type="checkbox"  
                            <!-- type="checkbox":复选框,可勾选/取消 -->

                            name="remember"  
                            <!-- name="remember":数据名 -->

                            value="yes"  
                            <!-- value="yes":勾选时提交的值 -->
                            <!-- 不勾选不提交数据,勾选提交remember=yes -->

                            checked  
                            <!-- checked:默认勾选状态 -->
                        >

                        记住登录状态
                        <!-- checkbox文字直接写在input后面 -->

                    </label>
                </div>

                <!-- 登录按钮 -->
                <button type="submit">登录</button>  
                <!-- type="submit":提交按钮,点击触发form提交 -->
                <!-- 按钮文字直接写在标签内 -->

                <!-- 重置按钮 -->
                <button type="reset">重置</button>  
                <!-- type="reset":重置按钮,点击清空表单所有输入 -->

            </form>

        </section>
    </main>

</body>
</html>
```

#### 【表单验证属性详解】
```html
<!-- HTML5表单验证属性速查表 -->

<!-- 1. required:必填验证 -->
<input type="text" required>
<!-- 效果:不填写提交时浏览器显示"请填写此字段" -->

<!-- 2. pattern:正则表达式验证 -->
<input type="text" pattern="[0-9]{11}">
<!-- 效果:只允许11位数字,如手机号验证 -->
<!-- [0-9]:数字范围,{11}:恰好11位 -->

<!-- 3. minlength/maxlength:长度验证 -->
<input type="text" minlength="3" maxlength="20">
<!-- 效果:最少3字符,最多20字符 -->

<!-- 4. min/max:数值范围验证(用于number类型) -->
<input type="number" min="1" max="100">
<!-- 效果:只允许输入1-100之间的数字 -->

<!-- 5. type验证:输入类型自动验证 -->
<input type="email">  
<!-- 自动验证邮箱格式,必须包含@符号 -->

<input type="url">  
<!-- 自动验证网址格式,必须以http://或https://开头 -->

<input type="tel" pattern="[0-9]{11}">  
<!-- type="tel"不自动验证,需配合pattern验证手机号 -->

<!-- 6. placeholder:提示文字(不参与验证) -->
<input type="text" placeholder="请输入关键词">
<!-- 效果:输入框为空时显示提示文字,输入后消失 -->
```

---

## 第2章 CSS3基础入门

### 2.1 CSS3引入方式详解

#### 【核心概念】CSS的作用
CSS(Cascading Style Sheets,层叠样式表)负责网页"美化":
- HTML定义结构(骨架)
- CSS定义样式(皮肤、服装、化妆)
- JavaScript定义行为(动作、交互)

#### 【CSS三种引入方式】
```html
<!-- 案例04:CSS引入方式对比 -->
<!-- 文件路径:frontend-practice/11-html-css-cases/04-css-introduction.html -->

<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>CSS引入方式实战</title>

    <!-- ========== 方式1:外部样式表(推荐) ========== -->
    <link rel="stylesheet" href="css/style.css">  
    <!-- link标签:引入外部资源 -->
    <!-- rel="stylesheet":声明这是样式表文件 -->
    <!-- href="css/style.css":CSS文件路径 -->
    <!-- 优点:可复用、易维护、浏览器缓存加快加载 -->
    <!-- 项目开发中99%使用外部样式表 -->

    <!-- ========== 方式2:内部样式表(临时调试) ========== -->
    <style>  
    <!-- style标签:内部样式块,直接写在HTML文件内 -->
    <!-- 适合临时测试、单页面Demo,不适合生产环境 -->

        body {
            background-color: #f5f5f5;  
            /* CSS规则格式:选择器 { 属性:值; } */
            /* body:选择器,选中<body>元素 */
            /* background-color:背景色属性 */
            /* #f5f5f5:浅灰色,十六进制颜色值 */
        }

        h1 {
            color: #1890ff;  
            /* color:文字颜色属性 */
            /* #1890ff:蓝色(腾讯蓝) */

            font-size: 28px;  
            /* font-size:字体大小 */
            /* 28px:像素单位,固定大小 */
            /* 推荐:移动端用rem单位,PC端用px */

            text-align: center;  
            /* text-align:文本对齐方式 */
            /* center:居中对齐,left左对齐,right右对齐 */
        }

    </style>  
    <!-- style结束标签 -->

</head>
<body>

    <h1>CSS引入方式对比</h1>

    <!-- ========== 方式3:内联样式(紧急修改) ========== -->
    <p style="color: red; font-weight: bold;">  
    <!-- style属性:直接在HTML标签上写CSS -->
    <!-- 格式:style="属性:值; 属性:值;" -->
    <!-- 优点:优先级最高,紧急修复样式问题 -->
    <!-- 缺点:不可复用、难以维护、HTML臃肿 -->
    <!-- 使用场景:紧急修复Bug、动态JS修改样式 -->

        这是内联样式设置的红色加粗文字
        <!-- 浏览器解析后文字显示为红色加粗 -->

    </p>

    <!-- 样式优先级(从高到低) -->
    <!-- 内联样式 > 内部样式 > 外部样式 -->
    <!-- 如果三种方式都设置了color,内联样式会生效 -->

</body>
</html>
```

#### 【小白避坑指南】
1. **外部样式表路径**:href路径写错会导致样式失效,建议先建`css/`文件夹再引入
2. **CSS规则顺序**:相同选择器后面的规则会覆盖前面的(层叠特性)
3. **分号必须写**:每个CSS属性后必须加分号`;`,否则后面的规则失效
4. **注释写法**:CSS注释用`/* */`,HTML注释用`<!-- -->`,不要混淆

---

### 2.2 CSS3选择器体系详解

#### 【核心概念】选择器的作用
选择器是CSS"瞄准工具",告诉浏览器"给哪个元素设置样式":
- `body`选择器:选中`<body>`标签
- `.logo`选择器:选中`class="logo"`的所有元素
- `#cart`选择器:选中`id="cart"`的唯一元素

#### 【选择器分类速查】
```css
/* 案例05:CSS选择器实战 */
/* 文件路径:frontend-practice/11-html-css-cases/css/selectors.css */

/* ========== 1. 基础选择器 ========== */

/* 标签选择器:选中所有指定标签 */
body {
    /* 选中所有<body>标签 */
    background-color: #f5f5f5;
}

h1 {
    /* 选中所有<h1>标签 */
    color: #1890ff;
}

p {
    /* 选中所有<p>标签 */
    line-height: 1.6;  
    /* line-height:行高(每行文字垂直间距) */
    /* 1.6:1.6倍字体大小,例如16px字体行高25.6px */
}

/* 类选择器:选中class属性指定值(最常用) */
.logo {
    /* 选中所有class="logo"的元素 */
    /* 类选择器格式:.类名 { } */
    font-size: 24px;
    color: #722ed1;
}

.search-form {
    /* 选中所有class="search-form"的元素 */
    border: 1px solid #d9d9d9;  
    /* border:边框属性 */
    /* 1px:边框宽度 */
    /* solid:实线边框(dashed虚线,dotted点线) */
    /* #d9d9d9:浅灰色 */
}

/* ID选择器:选中id属性指定值(唯一性) */
#cart {
    /* 选中id="cart"的唯一元素 */
    /* ID选择器格式:#id名 { } */
    /* 注意:一个页面id必须唯一,不要重复使用 */
    background-color: #fff7e6;
    padding: 10px;  
    /* padding:内边距(元素内容与边框间距) */
    /* 10px:上下左右都是10px */
}

/* 通配符选择器:选中所有元素(慎用) */
* {
    /* 选中页面所有元素 */
    /* 使用场景:设置全局样式(如字体、盒模型) */
    margin: 0;  
    /* margin:外边距(元素与元素间距) */
    /* 0:清空所有元素默认外边距 */

    padding: 0;  
    /* 清空所有元素默认内边距 */
    /* 浏览器会给很多元素默认间距,这会影响布局,建议清空 */

    box-sizing: border-box;  
    /* box-sizing:盒模型计算方式 */
    /* border-box:宽度包含padding和border(推荐) */
    /* content-box(默认):宽度不含padding和border(容易溢出) */
}


/* ========== 2. 组合选择器 ========== */

/* 并集选择器:同时选中多个元素 */
h1, h2, h3 {
    /* 同时选中h1、h2、h3三个标签 */
    /* 格式:选择器1, 选择器2, 选择器3 { } */
    /* 应用场景:设置统一标题样式 */
    font-weight: bold;  
    /* font-weight:字体粗细 */
    /* bold:加粗(normal正常,lighter更细) */
}

/* 后代选择器:选中某元素内的所有后代元素 */
nav a {
    /* 选中<nav>内所有的<a>标签(包括子元素、孙元素等) */
    /* 格式:父选择器 子选择器 { } */
    /* 应用场景:导航栏链接样式、文章内段落样式 */
    color: #595959;
    text-decoration: none;  
    /* text-decoration:文本装饰线 */
    /* none:无装饰线(去除链接默认下划线) */
    /* underline:下划线,overline:上划线,line-through:删除线 */
}

/* 子元素选择器:只选中直接子元素 */
nav > a {
    /* 只选中<nav>的直接子元素<a>,不选中孙元素<a> */
    /* 格式:父选择器 > 子选择器 { } */
    /* 区别后代选择器:后代选择器选中所有后代,子元素选择器只选中儿子 */
    margin-right: 15px;
}

/* 相邻兄弟选择器:选中紧挨着的下一个元素 */
h2 + p {
    /* 选中h2紧挨着的下一个p元素 */
    /* 格式:选择器 + 选择器 { } */
    /* 应用场景:标题后面第一个段落特殊样式 */
    font-size: 18px;
}

/* 通用兄弟选择器:选中后面所有兄弟元素 */
h2 ~ p {
    /* 选中h2后面所有的p兄弟元素 */
    /* 格式:选择器 ~ 选择器 { } */
    /* 应用场景:标题后面所有段落统一样式 */
    margin-top: 10px;
}


/* ========== 3. 属性选择器 ========== */

/* 选中有指定属性的元素 */
input[required] {
    /* 选中所有有required属性的input元素 */
    /* 格式:标签[属性名] { } */
    border-color: #fa8c16;
}

/* 选中属性等于指定值的元素 */
input[type="text"] {
    /* 选中所有type="text"的input元素 */
    /* 格式:标签[属性="值"] { } */
    border: 1px solid #d9d9d9;
    border-radius: 4px;  
    /* border-radius:圆角属性 */
    /* 4px:圆角半径,值越大越圆 */
}

/* 选中属性包含指定值的元素 */
a[href*="qq.com"] {
    /* 选中所有href包含"qq.com"的a元素 */
    /* *:包含匹配 */
    /* 例如:href="https://qq.com"、href="mail.qq.com"都会选中 */
    color: #1890ff;
}


/* ========== 4. 伪类选择器 ========== */

/* 鼠标悬停状态 */
a:hover {
    /* :hover:鼠标悬停在元素上时触发 */
    /* 应用场景:按钮悬停变色、链接悬停高亮 */
    color: #1890ff;
    text-decoration: underline;
}

/* 元素聚焦状态 */
input:focus {
    /* :focus:元素获得焦点时触发(如输入框点击后) */
    /* 应用场景:输入框聚焦高亮边框 */
    border-color: #1890ff;
    outline: none;  
    /* outline:浏览器默认聚焦轮廓线 */
    /* none:去除默认轮廓线(建议自定义聚焦样式后再去除) */
}

/* 元素激活状态(点击瞬间) */
button:active {
    /* :active:元素被激活时触发(鼠标按下瞬间) */
    /* 应用场景:按钮点击瞬间变深色 */
    background-color: #096dd9;
}

/* 第一个子元素 */
li:first-child {
    /* :first-child:选中父元素第一个子元素 */
    /* 应用场景:列表第一项特殊样式 */
    font-weight: bold;
}

/* 最后一个子元素 */
li:last-child {
    /* :last-child:选中父元素最后一个子元素 */
    margin-bottom: 0;
}

/* 第n个子元素 */
li:nth-child(2) {
    /* :nth-child(n):选中父元素第n个子元素 */
    /* n可以是数字、表达式、关键字 */
    /* 2:第2个子元素 */
    color: #722ed1;
}

/* 奇数子元素 */
li:nth-child(odd) {
    /* odd:奇数子元素(第1、3、5...个) */
    /* 应用场景:表格奇数行背景色 */
    background-color: #f6ffed;
}

/* 偶数子元素 */
li:nth-child(even) {
    /* even:偶数子元素(第2、4、6...个) */
    background-color: #e6f3ff;
}

/* 3n+1表达式(第1、4、7...个) */
li:nth-child(3n+1) {
    /* 3n+1:数学表达式,n从0开始 */
    /* n=0:第1个,n=1:第4个,n=2:第7个... */
    border-left: 3px solid #1890ff;
}


/* ========== 5. 伪元素选择器 ========== */

/* 元素内容前插入内容 */
p::before {
    /* ::before:在元素内容前插入虚拟元素 */
    /* 格式:选择器::before { content: "文字"; } */
    /* 注意:必须写content属性,否则不显示 */
    content: "★";  
    /* content:插入的内容 */
    /* 可以是文字、图片、计数器等 */

    color: #fa8c16;
    margin-right: 5px;
}

/* 元素内容后插入内容 */
p::after {
    /* ::after:在元素内容后插入虚拟元素 */
    content: "→";
    color: #1890ff;
    margin-left: 5px;
}

/* 首字母样式 */
p::first-letter {
    /* ::first-letter:选中块级元素首字母 */
    /* 应用场景:文章首字母放大、装饰 */
    font-size: 28px;
    color: #722ed1;
}

/* 首行样式 */
p::first-line {
    /* ::first-line:选中块级元素首行 */
    /* 注意:只对块级元素有效,inline元素无效 */
    font-weight: bold;
}
```

#### 【选择器优先级(权重)计算规则】
```css
/* 优先级从高到低 */

/* 1. 内联样式(权重1000) - 最高 */
<p style="color: red;">文字</p>

/* 2. ID选择器(权重100) */
#title { color: blue; }

/* 3. 类选择器、属性选择器、伪类选择器(权重10) */
.title { color: green; }         /* 类选择器 */
input[type="text"] { }           /* 属性选择器 */
a:hover { }                      /* 伪类选择器 */

/* 4. 标签选择器、伪元素选择器(权重1) */
h1 { color: black; }             /* 标签选择器 */
p::before { }                    /* 伪元素选择器 */

/* 5. 通配符选择器(权重0) - 最低 */
* { margin: 0; }


/* 权重计算示例 */
/* 场景:多个选择器设置同一个属性,哪个生效? */

<style>
    /* 规则1:标签选择器,权重1 */
    p { color: black; }

    /* 规则2:类选择器,权重10 */
    .text { color: blue; }

    /* 规则3:ID选择器,权重100 */
    #content { color: green; }

    /* 规则4:内联样式,权重1000 */
    <p id="content" class="text" style="color: red;">文字</p>
    /* 最终显示红色,内联样式优先级最高 */

    /* 权重相加规则 */
    /* .text p = 10 + 1 = 11 */
    .text p { color: purple; }
    /* 权重11,高于类选择器10,低于ID选择器100 */

    /* #content .text = 100 + 10 = 110 */
    #content .text { color: orange; }
    /* 权重110,高于ID选择器100 */
</style>
```

---

### 2.3 CSS3盒模型详解

#### 【核心概念】盒模型是什么?
每个HTML元素都是一个"盒子",盒子由四部分组成:
1. **内容(content)**:文字、图片等内容区域
2. **内边距(padding)**:内容与边框的间距(盒子内部空白)
3. **边框(border)**:盒子边缘线
4. **外边距(margin)**:盒子与盒子之间的间距(盒子外部空白)

#### 【盒模型可视化】
```html
<!-- 案例06:盒模型实战 -->
<!-- 文件路径:frontend-practice/11-html-css-cases/06-box-model.html -->

<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>盒模型实战 - 商品卡片</title>
    <style>
        /* 全局盒模型设置 */
        * {
            box-sizing: border-box;  
            /* box-sizing:盒模型计算方式 */
            /* border-box:宽度=内容+padding+border(推荐) */
            /* content-box(默认):宽度=内容,不含padding和border */
            /* 为什么推荐border-box? */
            /* 例:设置width:300px,padding:20px,border:1px */
            /* border-box:实际宽度300px(已包含padding和border) */
            /* content-box:实际宽度342px(300+20*2+1*2),容易溢出 */
        }

        /* 商品卡片样式 */
        .product-card {
            width: 300px;  
            /* width:盒子宽度 */
            /* border-box模式下,300px包含padding和border */

            height: 400px;  
            /* height:盒子高度 */

            padding: 20px;  
            /* padding:内边距 */
            /* 20px:上下左右都是20px */
            /* 也可以分开设置:padding-top/padding-right/padding-bottom/padding-left */

            border: 1px solid #d9d9d9;  
            /* border:边框 */
            /* 1px:边框宽度 */
            /* solid:实线边框 */
            /* #d9d9d9:浅灰色 */

            margin: 15px;  
            /* margin:外边距 */
            /* 15px:盒子与其他元素间距 */

            background-color: #fff;  
            /* background-color:背景色 */

            /* 盒子实际占用空间计算 */
            /* border-box模式:300px × 400px */
            /* content-box模式:(300+20*2+1*2) × (400+20*2+1*2) = 342px × 442px */
        }

        /* padding分方向设置 */
        .product-card-v2 {
            padding-top: 10px;       /* 上内边距 */
            padding-right: 15px;     /* 右内边距 */
            padding-bottom: 20px;    /* 下内边距 */
            padding-left: 15px;      /* 左内边距 */

            /* 简写方式1:四值语法 */
            /* padding: 上 右 下 左; (顺时针方向) */
            padding: 10px 15px 20px 15px;

            /* 简写方式2:三值语法 */
            /* padding: 上 左右 下; */
            padding: 10px 15px 20px;
            /* 上=10px,左右=15px,下=20px */

            /* 简写方式3:两值语法 */
            /* padding: 上下 左右; */
            padding: 10px 15px;
            /* 上下=10px,左右=15px */

            /* 简写方式4:单值语法 */
            /* padding: 上下左右; */
            padding: 10px;
            /* 四个方向都是10px */
        }

        /* margin分方向设置 */
        .product-card-v3 {
            margin-top: 10px;        /* 上外边距 */
            margin-right: auto;      /* 右外边距:auto自动计算(水平居中) */
            margin-bottom: 20px;     /* 下外边距 */
            margin-left: auto;       /* 左外边距:auto */

            /* 简写方式 */
            margin: 10px auto 20px auto;
            /* 上=10px,左右=auto(居中),下=20px */

            /* 块级元素水平居中经典写法 */
            margin: 0 auto;  
            /* 上下=0,左右=auto */
            /* 必须有明确宽度,width:300px */
            /* 否则auto无效(宽度100%,没空间居中) */
        }

        /* border分方向设置 */
        .product-card-v4 {
            border-top: 1px solid #1890ff;      /* 上边框 */
            border-right: 2px dashed #52c41a;   /* 右边框:dashed虚线 */
            border-bottom: 1px solid #fa8c16;   /* 下边框 */
            border-left: none;                  /* 左边框:none无边框 */

            /* 简写方式 */
            border: 1px solid #d9d9d9;
        }

        /* 盒模型可视化调试 */
        .debug-box {
            /* 调试技巧:用不同背景色区分盒模型区域 */
            background-color: #fff;             /* 内容区:白色 */
            padding: 20px;
            background-color: #e6f3ff;          /* padding区:浅蓝(会覆盖内容区背景) */
            border: 5px solid #1890ff;          /* border区:蓝色 */
            margin: 30px;
            /* margin区无背景色,显示父元素背景 */
        }
    </style>
</head>
<body>

    <h1>盒模型实战 - 商品卡片</h1>

    <div class="product-card">
        <!-- 商品卡片内容 -->
        <h3>馒头直播间</h3>
        <p>腾讯高管馒头直播分享AI产品实战经验</p>
    </div>

</body>
</html>
```

#### 【小白避坑指南】
```css
/* 避坑1:margin合并问题 */
.box1 {
    margin-bottom: 20px;
}
.box2 {
    margin-top: 30px;
}
/* 两个盒子间距不是20+30=50px,而是取最大值30px */
/* 解决方案:只设置一个margin,或用padding代替 */


/* 避坑2:margin塌陷问题 */
.parent {
    background-color: #f5f5f5;
}
.child {
    margin-top: 20px;
}
/* child的margin-top会传递给parent,导致parent顶部出现空白 */
/* 解决方案1:给parent加border-top:1px solid transparent; */
/* 解决方案2:给parent加padding-top:1px; */
/* 解决方案3:parent加overflow:hidden; */


/* 避坑3:inline元素盒模型特殊性 */
span {
    /* inline元素(如span、a)不支持width/height */
    width: 200px;     /* 无效! */
    height: 100px;    /* 无效! */

    /* padding上下会撑大行高,但不占空间 */
    padding: 10px;    /* 视觉有padding,但布局不占位,可能重叠 */

    /* margin上下无效 */
    margin: 10px;     /* margin左右有效,上下无效 */

    /* 解决方案:改成block或inline-block */
    display: inline-block;  /* inline-block支持完整盒模型 */
}
```

---

## 第3章 CSS3文本样式

### 3.1 字体样式详解

#### 【字体核心属性速查】
```css
/* 案例07:字体样式实战 */
/* 文件路径:frontend-practice/11-html-css-cases/css/fonts.css */

/* 字体族设置 */
body {
    font-family: "Microsoft YaHei", "微软雅黑", Arial, sans-serif;  
    /* font-family:字体族,多个字体用逗号分隔 */
    /* "Microsoft YaHei":首选字体(中文微软雅黑) */
    /* "微软雅黑":第二选择(兼容不同系统) */
    /* Arial:第三选择(英文Arial字体) */
    /* sans-serif:最终兜底(系统默认无衬线字体) */
    /* 字体选择规则:浏览器从左到右查找,找到第一个可用字体即停止 */
}

/* 字体大小 */
h1 {
    font-size: 32px;  
    /* font-size:字体大小 */
    /* px:像素单位,固定大小(推荐PC端使用) */
    /* rem:根元素倍数单位,响应式设计推荐(移动端) */
    /* em:父元素倍数单位,相对计算复杂,慎用 */
}

/* 字体粗细 */
.title {
    font-weight: bold;  
    /* font-weight:字体粗细 */
    /* bold:加粗(700) */
    /* normal:正常(400) */
    /* lighter:更细(300) */
    /* 也可以直接用数值:100-900 */
    font-weight: 700;  /* 等同于bold */
}

/* 字体样式 */
.subtitle {
    font-style: italic;  
    /* font-style:字体样式 */
    /* italic:斜体 */
    /* normal:正常 */
    /* oblique:倾斜(与italic略有不同) */
}

/* 小型大写字母 */
.abbreviation {
    font-variant: small-caps;  
    /* font-variant:字体变体 */
    /* small-caps:小型大写字母(如HTML显示为ʜᴛᴍʟ) */
    /* normal:正常 */
}

/* 字体简写方式 */
h2 {
    /* font:字体样式 字体粗细 字体大小/行高 字体族 */
    font: italic bold 24px/1.5 "Microsoft YaHei", sans-serif;
    /* 必须按顺序写,缺省值会使用默认值 */
}
```

---

### 3.2 文本样式详解

#### 【文本核心属性速查】
```css
/* 案例08:文本样式实战 */
/* 文件路径:frontend-practice/11-html-css-cases/css/text.css */

/* 文本颜色 */
.text-primary {
    color: #1890ff;  
    /* color:文本颜色 */
    /* 十六进制:#1890ff(推荐,颜色最准确) */
    /* RGB:rgb(24, 144, 255) */
    /* RGBA:rgba(24, 144, 255, 0.8),0.8透明度 */
    /* 颜色关键字:red、blue、green(不推荐,颜色不精确) */
}

/* 文本对齐 */
.text-center {
    text-align: center;  
    /* text-align:水平对齐方式 */
    /* center:居中对齐 */
    /* left:左对齐(默认) */
    /* right:右对齐 */
    /* justify:两端对齐(文字充满整行) */
}

/* 文本装饰线 */
.link {
    text-decoration: none;  
    /* text-decoration:文本装饰线 */
    /* none:无装饰线(去除链接默认下划线) */
    /* underline:下划线 */
    /* overline:上划线 */
    /* line-through:删除线 */
}

.link:hover {
    text-decoration: underline;  
    /* 鼠标悬停时显示下划线 */
}

/* 文本缩进 */
.article-paragraph {
    text-indent: 2em;  
    /* text-indent:首行缩进 */
    /* 2em:缩进2个字符宽度 */
    /* 应用场景:中文文章首行缩进两字符 */
}

/* 行高(行间距) */
.article-content {
    line-height: 1.6;  
    /* line-height:行高 */
    /* 1.6:1.6倍字体大小(推荐,响应式) */
    /* 24px:固定像素值 */
    /* 应用场景:提升文章可读性,避免文字拥挤 */
}

/* 字间距 */
.title-spacing {
    letter-spacing: 2px;  
    /* letter-spacing:字符间距 */
    /* 2px:每个字符间距2px */
    /* 应用场景:标题拉开字间距,更大气 */
}

/* 词间距(英文) */
.english-text {
    word-spacing: 5px;  
    /* word-spacing:单词间距 */
    /* 5px:每个单词间距5px */
    /* 只对英文有效,中文无效 */
}

/* 文本阴影 */
.text-shadow-demo {
    text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.3);  
    /* text-shadow:文本阴影 */
    /* 2px:水平偏移(右移2px) */
    /* 2px:垂直偏移(下移2px) */
    /* 4px:阴影模糊半径(越大越模糊) */
    /* rgba(0,0,0,0.3):阴影颜色(黑色30%透明度) */
}

/* 文本溢出处理 */
.overflow-text {
    white-space: nowrap;  
    /* white-space:空白处理方式 */
    /* nowrap:不换行(文本强制一行显示) */
    /* normal:正常换行(默认) */
    /* pre:保留空白和换行(类似<pre>标签) */

    overflow: hidden;  
    /* overflow:溢出处理方式 */
    /* hidden:隐藏溢出内容 */
    /* visible:显示溢出内容(默认) */
    /* scroll:显示滚动条 */
    /* auto:溢出时显示滚动条 */

    text-overflow: ellipsis;  
    /* text-overflow:溢出文本显示方式 */
    /* ellipsis:显示省略号... */
    /* clip:直接裁剪 */

    width: 200px;  
    /* 必须有宽度限制,否则文本溢出无效 */

    /* 三行代码组合实现单行文本溢出显示省略号 */
    /* white-space: nowrap; */
    /* overflow: hidden; */
    /* text-overflow: ellipsis; */
}

/* 多行文本溢出(仅webkit内核浏览器支持) */
.multi-line-overflow {
    display: -webkit-box;  
    /* -webkit-box:webkit盒模型 */

    -webkit-box-orient: vertical;  
    /* vertical:垂直方向排列 */

    -webkit-line-clamp: 3;  
    /* line-clamp:显示行数 */
    /* 3:最多显示3行,超出显示省略号 */

    overflow: hidden;
}

/* 文本转换 */
.uppercase-text {
    text-transform: uppercase;  
    /* text-transform:文本转换 */
    /* uppercase:全部大写 */
    /* lowercase:全部小写 */
    /* capitalize:首字母大写 */
}
```

---

## 第4章 CSS3背景与边框

### 4.1 背景样式详解

#### 【背景核心属性速查】
```css
/* 案例09:背景样式实战 */
/* 文件路径:frontend-practice/11-html-css-cases/css/background.css */

/* 背景颜色 */
.bg-color-demo {
    background-color: #f5f5f5;  
    /* background-color:背景色 */
    /* 十六进制:#f5f5f5(推荐) */
    /* RGB:rgb(245, 245, 245) */
    /* RGBA:rgba(245, 245, 245, 0.8),半透明背景 */
}

/* 背景图片 */
.bg-image-demo {
    background-image: url("../images/banner.jpg");  
    /* background-image:背景图片 */
    /* url():图片路径 */
    /* 相对路径:../images/banner.jpg(推荐) */
    /* 绝对路径:/images/banner.jpg */
    /* 注意:路径写错会导致背景图不显示 */
}

/* 背景重复 */
.bg-repeat-demo {
    background-image: url("../images/pattern.png");
    
    background-repeat: no-repeat;  
    /* background-repeat:背景重复方式 */
    /* no-repeat:不重复(显示一次) */
    /* repeat:重复(默认,平铺整个区域) */
    /* repeat-x:水平重复 */
    /* repeat-y:垂直重复 */
}

/* 背景位置 */
.bg-position-demo {
    background-image: url("../images/logo.png");
    background-repeat: no-repeat;
    
    background-position: center center;  
    /* background-position:背景位置 */
    /* center center:水平和垂直都居中 */
    /* left top:左上角 */
    /* right bottom:右下角 */
    /* 50px 100px:水平偏移50px,垂直偏移100px */
}

/* 背景尺寸 */
.bg-size-demo {
    background-image: url("../images/banner.jpg");
    background-repeat: no-repeat;
    
    background-size: cover;  
    /* background-size:背景尺寸 */
    /* cover:覆盖整个区域(图片可能裁剪) */
    /* contain:完整显示图片(可能留空白) */
    /* 100% 100%:宽高100%(拉伸可能变形) */
    /* 300px 200px:固定尺寸 */
}

/* 背景附着 */
.bg-attachment-demo {
    background-image: url("../images/bg.jpg");
    background-repeat: no-repeat;
    background-size: cover;
    
    background-attachment: fixed;  
    /* background-attachment:背景附着方式 */
    /* fixed:固定背景(滚动页面时背景不动) */
    /* scroll:跟随滚动(默认) */
}

/* 背景简写方式 */
.bg-shortcut-demo {
    /* background:颜色 图片 重复 位置 尺寸 */
    background: #f5f5f5 url("../images/bg.jpg") no-repeat center center cover;
    /* 顺序可调整,缺省值使用默认值 */
}

/* 多背景图层 */
.multi-bg-demo {
    /* 多个背景用逗号分隔,从上到下叠加 */
    background-image: 
        url("../images/icon.png"),   /* 第一层:图标 */
        url("../images/bg.jpg");     /* 第二层:背景图 */
    
    background-position: 
        right top,      /* 图标位置:右上角 */
        center center;  /* 背景图位置:居中 */
    
    background-repeat: 
        no-repeat,      /* 图标不重复 */
        no-repeat;      /* 背景图不重复 */
}

/* 背景渐变 */
.gradient-demo {
    /* 线性渐变 */
    background: linear-gradient(to right, #1890ff, #722ed1);  
    /* linear-gradient:线性渐变 */
    /* to right:方向(从左到右) */
    /* #1890ff:起始颜色(蓝色) */
    /* #722ed1:结束颜色(紫色) */
    
    /* 多色渐变 */
    background: linear-gradient(
        to bottom, 
        #1890ff 0%,    /* 顶部:蓝色 */
        #52c41a 50%,   /* 中部:绿色 */
        #fa8c16 100%   /* 底部:橙色 */
    );
    
    /* 径向渐变(圆形扩散) */
    background: radial-gradient(circle, #1890ff, #f5f5f5);
    /* circle:圆形渐变 */
    /* #1890ff:中心颜色 */
    /* #f5f5f5:外围颜色 */
}
```

---

### 4.2 边框样式详解

#### 【边框核心属性速查】
```css
/* 案例10:边框样式实战 */
/* 文件路径:frontend-practice/11-html-css-cases/css/border.css */

/* 边框基础 */
.border-demo {
    border: 1px solid #d9d9d9;  
    /* border:边框简写 */
    /* 1px:边框宽度 */
    /* solid:边框样式 */
    /* #d9d9d9:边框颜色 */
}

/* 边框样式详解 */
.border-styles {
    /* border-style:边框样式 */
    border-style: solid;     /* 实线 */
    border-style: dashed;    /* 虚线 */
    border-style: dotted;    /* 点线 */
    border-style: double;    /* 双线 */
    border-style: none;      /* 无边框 */
}

/* 边框分方向 */
.border-directions {
    border-top: 1px solid #1890ff;      /* 上边框 */
    border-right: 2px dashed #52c41a;   /* 右边框 */
    border-bottom: 1px solid #fa8c16;   /* 下边框 */
    border-left: none;                  /* 左边框(无边框) */
}

/* 圆角边框 */
.border-radius-demo {
    border-radius: 4px;  
    /* border-radius:圆角半径 */
    /* 4px:四个角都是4px圆角 */
    /* 50%:圆形(宽高相等时) */
    
    /* 分角设置 */
    border-radius: 10px 20px 30px 40px;  
    /* 顺时针:左上 右上 右下 左下 */
    
    /* 椭圆圆角 */
    border-radius: 50px/25px;  
    /* 50px:水平半径 */
    /* 25px:垂直半径 */
    /* 形成椭圆圆角 */
}

/* 边框阴影 */
.box-shadow-demo {
    box-shadow: 2px 2px 8px rgba(0, 0, 0, 0.2);  
    /* box-shadow:盒子阴影 */
    /* 2px:水平偏移(右移) */
    /* 2px:垂直偏移(下移) */
    /* 8px:模糊半径 */
    /* rgba(0,0,0,0.2):阴影颜色(黑色20%透明度) */
    
    /* 内阴影 */
    box-shadow: inset 0 0 10px rgba(0, 0, 0, 0.3);  
    /* inset:内阴影(阴影在盒子内部) */
    
    /* 多层阴影 */
    box-shadow: 
        0 2px 4px rgba(0, 0, 0, 0.1),   /* 第一层阴影 */
        0 4px 8px rgba(0, 0, 0, 0.2);   /* 第二层阴影 */
}

/* 边框图片 */
.border-image-demo {
    border: 10px solid transparent;  
    /* 必须先设置边框宽度,transparent透明边框 */
    
    border-image: url("../images/border.png") 30 round;  
    /* border-image:边框图片 */
    /* url():图片路径 */
    /* 30:图片切片位置 */
    /* round:重复方式(round平铺,stretch拉伸) */
}
```

---

## 第5章 Flexbox弹性盒布局

### 5.1 Flexbox基础概念

#### 【核心概念】Flexbox是什么?
Flexbox(Flexible Box,弹性盒布局)是CSS3最强大的布局工具:
- 一维布局系统(一次处理一行或一列)
- 自动计算子元素尺寸和位置
- 轻松实现水平居中、垂直居中、等分布局
- 响应式布局神器

#### 【Flexbox核心术语】
```html
<!-- Flex容器和Flex项目 -->
<!-- 案例11:Flexbox基础实战 -->
<!-- 文件路径:frontend-practice/11-html-css-cases/11-flexbox-basic.html -->

<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Flexbox基础实战</title>
    <style>
        /* Flex容器(父元素) */
        .flex-container {
            display: flex;  
            /* display: flex:将元素设为Flex容器 */
            /* 子元素自动成为Flex项目 */
            /* Flex项目默认:水平排列、不换行、自动伸缩 */

            /* Flex容器属性详解 */
            
            /* 1. flex-direction:主轴方向(排列方向) */
            flex-direction: row;  
            /* row:水平排列(从左到右,默认) */
            /* row-reverse:水平反向(从右到左) */
            /* column:垂直排列(从上到下) */
            /* column-reverse:垂直反向(从下到上) */

            /* 2. flex-wrap:换行方式 */
            flex-wrap: wrap;  
            /* nowrap:不换行(项目压缩,默认) */
            /* wrap:换行(项目不压缩,自动换行) */
            /* wrap-reverse:反向换行 */

            /* 3. justify-content:主轴对齐方式(水平对齐) */
            justify-content: center;  
            /* flex-start:起点对齐(左对齐,默认) */
            /* flex-end:终点对齐(右对齐) */
            /* center:居中对齐 */
            /* space-between:两端对齐(两端无间距,中间等分) */
            /* space-around:环绕间距(每个项目两侧相等间距) */
            /* space-evenly:完全等分(所有间距完全相等) */

            /* 4. align-items:交叉轴对齐方式(垂直对齐) */
            align-items: center;  
            /* stretch:拉伸填满(默认) */
            /* flex-start:起点对齐(顶部对齐) */
            /* flex-end:终点对齐(底部对齐) */
            /* center:居中对齐 */
            /* baseline:基线对齐(文字基线) */

            /* 5. align-content:多行对齐方式(多根轴线对齐) */
            align-content: space-between;  
            /* 只在flex-wrap:wrap换行时有效 */
            /* stretch:拉伸填满 */
            /* flex-start:起点对齐 */
            /* flex-end:终点对齐 */
            /* center:居中对齐 */
            /* space-between:两端对齐 */
            /* space-around:环绕间距 */

            /* Flex容器简写 */
            flex-flow: row wrap;  
            /* flex-flow:flex-direction + flex-wrap简写 */
        }

        /* Flex项目(子元素) */
        .flex-item {
            /* Flex项目属性详解 */

            /* 1. flex-grow:放大比例 */
            flex-grow: 1;  
            /* flex-grow:放大比例 */
            /* 0:不放大(默认) */
            /* 1:放大1份(剩余空间等分) */
            /* 2:放大2份(占2倍空间) */
            /* 应用场景:等分布局,如导航栏菜单 */

            /* 2. flex-shrink:缩小比例 */
            flex-shrink: 1;  
            /* flex-shrink:缩小比例 */
            /* 1:可缩小(默认) */
            /* 0:不缩小(固定尺寸) */
            /* 应用场景:固定宽度项目不被压缩 */

            /* 3. flex-basis:基准尺寸 */
            flex-basis: 200px;  
            /* flex-basis:基准尺寸 */
            /* auto:使用项目自身宽度(默认) */
            /* 200px:固定基准宽度 */
            /* 优先级高于width */

            /* 4. flex:简写方式 */
            flex: 1;  
            /* flex:grow shrink basis简写 */
            /* flex: 1; 等同于 flex: 1 1 0%; */
            /* flex: auto; 等同于 flex: 1 1 auto; */
            /* flex: none; 等同于 flex: 0 0 auto; */
            /* 最常用:flex: 1;(等分放大,可缩小) */

            /* 5. order:排列顺序 */
            order: 1;  
            /* order:排列顺序 */
            /* 0:默认顺序 */
            /* 1:排在后面 */
            /* -1:排在前面 */
            /* 应用场景:调整项目顺序 */

            /* 6. align-self:单独对齐方式 */
            align-self: flex-end;  
            /* align-self:单独设置项目对齐方式 */
            /* 覆盖容器的align-items */
            /* auto:继承容器align-items */
            /* flex-start/flex-end/center/stretch/baseline */
        }

        /* 经典应用:水平垂直居中 */
        .center-box {
            display: flex;
            justify-content: center;  /* 水平居中 */
            align-items: center;      /* 垂直居中 */
            width: 300px;
            height: 200px;
            border: 1px solid #d9d9d9;
        }
    </style>
</head>
<body>

    <!-- Flex容器示例 -->
    <div class="flex-container">
        <div class="flex-item" style="background:#e6f3ff;">项目1</div>
        <div class="flex-item" style="background:#f6ffed;">项目2</div>
        <div class="flex-item" style="background:#fff7e6;">项目3</div>
    </div>

    <!-- 水平垂直居中示例 -->
    <div class="center-box">
        <p>居中内容</p>
    </div>

</body>
</html>
```

---

### 5.2 Flexbox实战案例

#### 【案例12:导航栏布局】
```html
<!-- 文件路径:frontend-practice/11-html-css-cases/12-flexbox-navbar.html -->

<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Flexbox实战 - 导航栏</title>
    <style>
        /* 导航栏容器 */
        .navbar {
            display: flex;  
            /* Flex布局 */

            justify-content: space-between;  
            /* 两端对齐:Logo在左,菜单在右 */

            align-items: center;  
            /* 垂直居中 */

            padding: 10px 20px;
            background-color: #fff;
            border-bottom: 1px solid #d9d9d9;
        }

        /* Logo区域 */
        .logo {
            flex-shrink: 0;  
            /* 不缩小:固定宽度 */

            font-size: 24px;
            font-weight: bold;
            color: #1890ff;
        }

        /* 菜单区域 */
        .nav-menu {
            display: flex;  
            /* 菜单也用Flex布局 */

            gap: 20px;  
            /* gap:项目间距(CSS3新属性) */
            /* 等同于给每个项目加margin-right,更简洁 */
        }

        /* 菜单项 */
        .nav-menu a {
            color: #595959;
            text-decoration: none;
            padding: 8px 12px;
            border-radius: 4px;
        }

        .nav-menu a:hover {
            background-color: #e6f3ff;
            color: #1890ff;
        }
    </style>
</head>
<body>

    <nav class="navbar">
        <div class="logo">腾讯商城</div>
        <div class="nav-menu">
            <a href="#">首页</a>
            <a href="#">商品</a>
            <a href="#">购物车</a>
            <a href="#">我的</a>
        </div>
    </nav>

</body>
</html>
```

#### 【案例13:商品列表布局】
```html
<!-- 文件路径:frontend-practice/11-html-css-cases/13-flexbox-products.html -->

<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Flexbox实战 - 商品列表</title>
    <style>
        /* 商品列表容器 */
        .product-list {
            display: flex;  
            /* Flex布局 */

            flex-wrap: wrap;  
            /* 换行:商品卡片自动换行 */

            gap: 15px;  
            /* 商品间距 */

            padding: 20px;
        }

        /* 商品卡片 */
        .product-card {
            flex: 0 0 calc(25% - 15px);  
            /* flex:grow shrink basis */
            /* 0:不放大 */
            /* 0:不缩小 */
            /* calc(25% - 15px):宽度25%减去间距 */
            /* 一行4个商品 */

            /* 或者用固定宽度 */
            /* flex: 0 0 280px; */
            /* 固定宽度280px,自动换行 */

            border: 1px solid #d9d9d9;
            border-radius: 8px;
            padding: 15px;
            background-color: #fff;
        }

        /* 商品图片 */
        .product-image {
            width: 100%;
            height: 200px;
            object-fit: cover;  
            /* object-fit:图片填充方式 */
            /* cover:覆盖区域(可能裁剪) */
            /* contain:完整显示(可能留白) */
        }

        /* 商品信息 */
        .product-info {
            padding: 10px 0;
        }

        .product-name {
            font-size: 16px;
            font-weight: bold;
            margin-bottom: 5px;
        }

        .product-price {
            color: #fa8c16;
            font-size: 20px;
            font-weight: bold;
        }
    </style>
</head>
<body>

    <div class="product-list">
        <!-- 商品1 -->
        <div class="product-card">
            <img src="../images/product1.jpg" alt="商品1" class="product-image">
            <div class="product-info">
                <h3 class="product-name">馒头直播间</h3>
                <p class="product-price">¥99.00</p>
            </div>
        </div>

        <!-- 商品2 -->
        <div class="product-card">
            <img src="../images/product2.jpg" alt="商品2" class="product-image">
            <div class="product-info">
                <h3 class="product-name">AI实战课程</h3>
                <p class="product-price">¥199.00</p>
            </div>
        </div>

        <!-- 更多商品... -->
    </div>

</body>
</html>
```

---

## 第6章 Grid网格布局

### 6.1 Grid基础概念

#### 【核心概念】Grid是什么?
CSS Grid是二维布局系统(同时处理行和列):
- 更强大的布局能力(表格式布局)
- 精确控制行和列
- 适合复杂页面布局(如网页整体框架)

#### 【Grid核心术语】
```html
<!-- 案例14:Grid基础实战 -->
<!-- 文件路径:frontend-practice/11-html-css-cases/14-grid-basic.html -->

<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Grid基础实战</title>
    <style>
        /* Grid容器 */
        .grid-container {
            display: grid;  
            /* display: grid:将元素设为Grid容器 */
            /* 子元素自动成为Grid项目 */

            /* Grid容器属性详解 */

            /* 1. grid-template-columns:列轨道定义 */
            grid-template-columns: 200px 200px 200px;  
            /* 固定宽度:3列每列200px */

            grid-template-columns: 1fr 1fr 1fr;  
            /* fr单位:比例单位 */
            /* 1fr:占1份空间 */
            /* 3列等分 */

            grid-template-columns: 1fr 2fr 1fr;  
            /* 不等分:第2列占2倍空间 */

            grid-template-columns: repeat(3, 1fr);  
            /* repeat():重复函数 */
            /* repeat(3, 1fr):重复3次1fr */
            /* 等同于1fr 1fr 1fr */

            grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));  
            /* auto-fit:自动适应列数 */
            /* minmax():最小最大值 */
            /* 最小200px,最大1fr */
            /* 自动计算列数,响应式布局神器 */

            /* 2. grid-template-rows:行轨道定义 */
            grid-template-rows: 100px 200px 100px;  
            /* 固定高度:3行 */

            grid-template-rows: auto;  
            /* auto:自动高度(根据内容) */

            /* 3. grid-gap:网格间距 */
            grid-gap: 10px;  
            /* grid-gap:行列间距简写 */
            /* 也可以分开设置: */
            grid-row-gap: 10px;     /* 行间距 */
            grid-column-gap: 15px;  /* 列间距 */

            /* 4. grid-template-areas:区域命名 */
            grid-template-areas:
                "header header header"
                "sidebar main main"
                "footer footer footer";
            /* 用名字定义布局结构 */
            /* header占3列,sidebar占1列,main占2列,footer占3列 */

            /* 5. justify-items:水平对齐(项目在格子内) */
            justify-items: center;  
            /* start:起点对齐 */
            /* end:终点对齐 */
            /* center:居中对齐 */
            /* stretch:拉伸填满(默认) */

            /* 6. align-items:垂直对齐(项目在格子内) */
            align-items: center;  
            /* start/end/center/stretch */

            /* 7. justify-content:整个网格水平对齐 */
            justify-content: center;  
            /* 当网格总宽度小于容器宽度时生效 */

            /* 8. align-content:整个网格垂直对齐 */
            align-content: center;
        }

        /* Grid项目 */
        .grid-item {
            /* Grid项目属性 */

            /* 1. grid-column-start/end:列起始位置 */
            grid-column-start: 1;  
            /* 从第1列开始 */

            grid-column-end: 3;  
            /* 到第3列结束(不含第3列) */
            /* 占据第1、2列 */

            /* 简写方式 */
            grid-column: 1 / 3;  
            /* grid-column: start / end */

            /* 跨越多列 */
            grid-column: span 2;  
            /* span 2:跨越2列 */

            /* 2. grid-row-start/end:行起始位置 */
            grid-row: 1 / 2;  
            /* 占据第1行 */

            /* 3. grid-area:区域命名 */
            grid-area: header;  
            /* 对应grid-template-areas中的"header"区域 */

            /* 4. justify-self:单独水平对齐 */
            justify-self: center;

            /* 5. align-self:单独垂直对齐 */
            align-self: center;
        }

        /* 经典应用:网页整体布局 */
        .page-layout {
            display: grid;
            grid-template-columns: 200px 1fr;
            /* 左侧栏200px,右侧自适应 */
            
            grid-template-rows: 60px 1fr 40px;
            /* 页头60px,内容自适应,页脚40px */

            grid-template-areas:
                "header header"
                "sidebar main"
                "footer footer";

            height: 100vh;
            /* 100vh:视窗高度100%(整个屏幕高度) */
        }

        .page-header {
            grid-area: header;
            background-color: #fff;
            border-bottom: 1px solid #d9d9d9;
        }

        .page-sidebar {
            grid-area: sidebar;
            background-color: #f5f5f5;
        }

        .page-main {
            grid-area: main;
            background-color: #fff;
        }

        .page-footer {
            grid-area: footer;
            background-color: #f5f5f5;
            border-top: 1px solid #d9d9d9;
        }
    </style>
</head>
<body>

    <!-- 网页整体布局示例 -->
    <div class="page-layout">
        <header class="page-header">页头</header>
        <aside class="page-sidebar">侧边栏</aside>
        <main class="page-main">主内容</main>
        <footer class="page-footer">页脚</footer>
    </div>

</body>
</html>
```

---

### 6.2 Grid实战案例

#### 【案例15:商品网格展示】
```html
<!-- 文件路径:frontend-practice/11-html-css-cases/15-grid-products.html -->

<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Grid实战 - 商品网格</title>
    <style>
        /* 商品网格容器 */
        .product-grid {
            display: grid;
            
            /* 响应式网格:自动适应列数 */
            grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));  
            /* auto-fit:自动计算列数 */
            /* minmax(280px, 1fr):最小280px,最大等分 */
            /* 效果:屏幕宽显示4列,窄显示3列,更窄显示2列 */

            gap: 20px;  
            /* 商品间距 */

            padding: 20px;
        }

        /* 商品卡片 */
        .product-card {
            border: 1px solid #d9d9d9;
            border-radius: 8px;
            padding: 15px;
            background-color: #fff;
            transition: all 0.3s;  
            /* transition:过渡动画 */
            /* all:所有属性动画 */
            /* 0.3s:动画时长0.3秒 */
        }

        .product-card:hover {
            transform: translateY(-5px);  
            /* transform:变换 */
            /* translateY(-5px):向上移动5px */

            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
        }
    </style>
</head>
<body>

    <div class="product-grid">
        <!-- 商品卡片会自动排列成网格 -->
        <div class="product-card">商品1</div>
        <div class="product-card">商品2</div>
        <div class="product-card">商品3</div>
        <div class="product-card">商品4</div>
        <div class="product-card">商品5</div>
        <!-- 更多商品... -->
    </div>

</body>
</html>
```

---

## 第7章 响应式设计基础

### 7.1 响应式设计核心概念

#### 【核心概念】响应式设计是什么?
响应式设计(Responsive Design)让网页适配不同设备:
- 手机(宽度320px-768px)
- 平板(宽度768px-1024px)
- PC(宽度1024px以上)

#### 【响应式核心技术】
1. **Viewport设置**:HTML中`<meta name="viewport">`
2. **媒体查询**:CSS中`@media`规则
3. **弹性单位**:rem、%、vw/vh
4. **弹性布局**:Flexbox、Grid

---

### 7.2 媒体查询详解

#### 【媒体查询语法】
```css
/* 案例16:媒体查询实战 */
/* 文件路径:frontend-practice/11-html-css-cases/css/media-queries.css */

/* 基础语法 */
@media screen and (max-width: 768px) {
    /* 媒体查询格式:@media 设备类型 and (条件) { } */
    /* screen:屏幕设备(还有print打印机、all所有设备) */
    /* max-width: 768px:条件,宽度≤768px时生效 */
    /* 应用场景:手机端样式 */

    body {
        font-size: 14px;  
        /* 手机端字体更小 */
    }
}

/* 多条件媒体查询 */
@media screen and (min-width: 768px) and (max-width: 1024px) {
    /* min-width: 768px:宽度≥768px */
    /* max-width: 1024px:宽度≤1024px */
    /* 范围:768px-1024px,平板端 */

    .product-grid {
        grid-template-columns: repeat(2, 1fr);  
        /* 平板端显示2列 */
    }
}

/* 断点推荐 */
/* 手机端:≤768px */
@media screen and (max-width: 768px) {
    /* 移动端样式 */
}

/* 平板端:768px-1024px */
@media screen and (min-width: 768px) and (max-width: 1024px) {
    /* 平板样式 */
}

/* PC端:≥1024px */
@media screen and (min-width: 1024px) {
    /* PC样式 */
}


/* 响应式布局实战 */
/* PC端:商品4列 */
.product-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);  
    /* 默认PC端4列 */
    gap: 20px;
}

/* 平板端:商品3列 */
@media screen and (max-width: 1024px) {
    .product-grid {
        grid-template-columns: repeat(3, 1fr);
    }
}

/* 手机端:商品2列 */
@media screen and (max-width: 768px) {
    .product-grid {
        grid-template-columns: repeat(2, 1fr);
    }
}

/* 超小屏:商品1列 */
@media screen and (max-width: 480px) {
    .product-grid {
        grid-template-columns: 1fr;
    }
}
```

---

### 7.3 响应式单位详解

#### 【响应式单位速查】
```css
/* 案例17:响应式单位实战 */
/* 文件路径:frontend-practice/11-html-css-cases/css/responsive-units.css */

/* 1. rem单位(根元素倍数) */
html {
    font-size: 16px;  
    /* 根元素字体大小16px */
}

body {
    font-size: 1rem;  
    /* 1rem = 16px(根元素字体大小) */
}

h1 {
    font-size: 2rem;  
    /* 2rem = 32px */
}

/* 响应式rem设置 */
@media screen and (max-width: 768px) {
    html {
        font-size: 14px;  
        /* 手机端根元素字体更小 */
        /* 所有rem单位自动缩小 */
    }
}


/* 2. 百分比单位% */
.product-card {
    width: 25%;  
    /* 宽度25%(父元素宽度的25%) */
    /* 父元素1000px → 子元素250px */
}

/* 3. vw/vh单位(视窗单位) */
.full-width-banner {
    width: 100vw;  
    /* vw:视窗宽度(viewport width) */
    /* 100vw:视窗宽度100%(整个屏幕宽度) */
    /* 50vw:视窗宽度50% */
}

.full-height-section {
    height: 100vh;  
    /* vh:视窗高度(viewport height) */
    /* 100vh:视窗高度100%(整个屏幕高度) */
    /* 应用场景:全屏封面、单屏页面 */
}

/* 4. calc()计算函数 */
.sidebar-layout {
    width: calc(100% - 200px);  
    /* calc():动态计算 */
    /* 100% - 200px:父元素宽度减去200px */
    /* 应用场景:侧边栏布局 */
}
```

---

## 第8章 综合实战案例

### 8.1 案例18:商城首页完整实现

```html
<!-- 文件路径:frontend-practice/11-html-css-cases/18-shopping-home.html -->

<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>综合实战 - 商城首页</title>
    <style>
        /* ========== 全局样式 ========== */
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }

        body {
            font-family: "Microsoft YaHei", sans-serif;
            font-size: 16px;
            line-height: 1.6;
            color: #595959;
            background-color: #f5f5f5;
        }

        /* ========== 导航栏 ========== */
        .navbar {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: 15px 20px;
            background-color: #fff;
            border-bottom: 1px solid #d9d9d9;
            position: sticky;  
            /* position: sticky:粘性定位 */
            /* top: 0:滚动到顶部时固定在顶部 */
            /* 应用场景:导航栏滚动时固定 */
            top: 0;
            z-index: 1000;  
            /* z-index:层叠顺序 */
            /* 数值越大越在上层 */
        }

        .logo {
            font-size: 24px;
            font-weight: bold;
            color: #1890ff;
        }

        .nav-menu {
            display: flex;
            gap: 20px;
        }

        .nav-menu a {
            color: #595959;
            text-decoration: none;
            padding: 8px 12px;
            border-radius: 4px;
            transition: all 0.3s;
        }

        .nav-menu a:hover {
            background-color: #e6f3ff;
            color: #1890ff;
        }

        /* ========== Banner区域 ========== */
        .banner {
            width: 100%;
            height: 400px;
            background: linear-gradient(135deg, #1890ff, #722ed1);  
            /* 135deg:渐变角度135度(左上到右下) */
            display: flex;
            justify-content: center;
            align-items: center;
            color: #fff;
            text-align: center;
        }

        .banner h1 {
            font-size: 48px;
            margin-bottom: 20px;
        }

        .banner p {
            font-size: 20px;
            opacity: 0.9;
        }

        /* ========== 商品列表 ========== */
        .products-section {
            padding: 30px 20px;
            max-width: 1200px;
            margin: 0 auto;  
            /* max-width:最大宽度 */
            /* margin: 0 auto:居中对齐 */
        }

        .section-title {
            font-size: 28px;
            color: #262626;
            margin-bottom: 20px;
            text-align: center;
        }

        .product-grid {
            display: grid;
            grid-template-columns: repeat(4, 1fr);
            gap: 20px;
        }

        .product-card {
            background-color: #fff;
            border-radius: 8px;
            overflow: hidden;  
            /* overflow: hidden:隐藏溢出内容 */
            /* 应用场景:圆角边框,防止子元素溢出 */
            transition: all 0.3s;
            cursor: pointer;  
            /* cursor: pointer:鼠标指针变成手型 */
        }

        .product-card:hover {
            transform: translateY(-5px);
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
        }

        .product-image {
            width: 100%;
            height: 200px;
            background-color: #e6f3ff;
            display: flex;
            justify-content: center;
            align-items: center;
            font-size: 48px;
            color: #1890ff;
        }

        .product-info {
            padding: 15px;
        }

        .product-name {
            font-size: 18px;
            color: #262626;
            margin-bottom: 8px;
        }

        .product-desc {
            font-size: 14px;
            color: #8c8c8c;
            margin-bottom: 10px;
        }

        .product-price {
            font-size: 22px;
            color: #fa8c16;
            font-weight: bold;
        }

        /* ========== 页脚 ========== */
        .footer {
            background-color: #262626;
            color: #fff;
            padding: 30px 20px;
            text-align: center;
        }

        .footer-links {
            display: flex;
            justify-content: center;
            gap: 30px;
            margin-bottom: 20px;
        }

        .footer-links a {
            color: #fff;
            text-decoration: none;
        }

        .footer-links a:hover {
            color: #1890ff;
        }

        /* ========== 响应式设计 ========== */
        @media screen and (max-width: 1024px) {
            .product-grid {
                grid-template-columns: repeat(3, 1fr);
            }
        }

        @media screen and (max-width: 768px) {
            .navbar {
                flex-direction: column;
                gap: 15px;
            }

            .banner {
                height: 300px;
            }

            .banner h1 {
                font-size: 32px;
            }

            .product-grid {
                grid-template-columns: repeat(2, 1fr);
            }
        }

        @media screen and (max-width: 480px) {
            .product-grid {
                grid-template-columns: 1fr;
            }

            .banner h1 {
                font-size: 24px;
            }
        }
    </style>
</head>
<body>

    <!-- 导航栏 -->
    <nav class="navbar">
        <div class="logo">腾讯商城</div>
        <div class="nav-menu">
            <a href="#">首页</a>
            <a href="#">商品</a>
            <a href="#">购物车</a>
            <a href="#">我的</a>
        </div>
    </nav>

    <!-- Banner区域 -->
    <section class="banner">
        <h1>馒头直播间热销商品</h1>
        <p>AI产品实战经验分享,助力职场进阶</p>
    </section>

    <!-- 商品列表 -->
    <section class="products-section">
        <h2 class="section-title">热门推荐</h2>
        <div class="product-grid">
            <!-- 商品卡片 -->
            <div class="product-card">
                <div class="product-image">📱</div>
                <div class="product-info">
                    <h3 class="product-name">馒头直播间</h3>
                    <p class="product-desc">AI产品实战经验分享</p>
                    <p class="product-price">¥99.00</p>
                </div>
            </div>

            <div class="product-card">
                <div class="product-image">💻</div>
                <div class="product-info">
                    <h3 class="product-name">AI实战课程</h3>
                    <p class="product-desc">从入门到精通完整课程</p>
                    <p class="product-price">¥199.00</p>
                </div>
            </div>

            <div class="product-card">
                <div class="product-image">📚</div>
                <div class="product-info">
                    <h3 class="product-name">技术书籍</h3>
                    <p class="product-desc">前端开发权威指南</p>
                    <p class="product-price">¥59.00</p>
                </div>
            </div>

            <div class="product-card">
                <div class="product-image">🎓</div>
                <div class="product-info">
                    <h3 class="product-name">在线训练营</h3>
                    <p class="product-desc">30天快速入门前端</p>
                    <p class="product-price">¥299.00</p>
                </div>
            </div>
        </div>
    </section>

    <!-- 页脚 -->
    <footer class="footer">
        <div class="footer-links">
            <a href="#">隐私政策</a>
            <a href="#">用户协议</a>
            <a href="#">联系我们</a>
            <a href="#">帮助中心</a>
        </div>
        <p>© 2026 腾讯商城 版权所有</p>
    </footer>

</body>
</html>
```

---

### 8.2 案例19:高级表单样式

```html
<!-- 文件路径:frontend-practice/11-html-css-cases/19-advanced-form.html -->

<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>高级表单样式实战</title>
    <style>
        /* ========== 表单容器 ========== */
        .form-container {
            max-width: 500px;
            margin: 50px auto;
            padding: 30px;
            background-color: #fff;
            border-radius: 12px;
            box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
        }

        .form-title {
            font-size: 24px;
            color: #262626;
            text-align: center;
            margin-bottom: 30px;
        }

        /* ========== 表单项 ========== */
        .form-group {
            margin-bottom: 20px;
        }

        .form-label {
            display: block;
            font-size: 14px;
            color: #595959;
            margin-bottom: 8px;
        }

        .form-input {
            width: 100%;
            height: 40px;
            padding: 10px 15px;
            border: 1px solid #d9d9d9;
            border-radius: 4px;
            font-size: 14px;
            transition: all 0.3s;
        }

        .form-input:focus {
            border-color: #1890ff;
            box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.2);  
            /* 外发光效果:蓝色阴影 */
            outline: none;
        }

        /* ========== 表单验证样式 ========== */
        .form-input:valid {
            border-color: #52c41a;  
            /* :valid:验证通过时触发 */
        }

        .form-input:invalid {
            border-color: #f5222d;  
            /* :invalid:验证失败时触发 */
        }

        /* ========== 下拉选择框 ========== */
        .form-select {
            width: 100%;
            height: 40px;
            padding: 10px 15px;
            border: 1px solid #d9d9d9;
            border-radius: 4px;
            font-size: 14px;
            background-color: #fff;
            cursor: pointer;
        }

        /* ========== 多行文本框 ========== */
        .form-textarea {
            width: 100%;
            min-height: 100px;
            padding: 10px 15px;
            border: 1px solid #d9d9d9;
            border-radius: 4px;
            font-size: 14px;
            resize: vertical;  
            /* resize:调整大小方式 */
            /* vertical:只能垂直调整高度 */
            /* horizontal:只能水平调整宽度 */
            /* both:可调整宽高 */
            /* none:不可调整 */
        }

        /* ========== 复选框和单选框自定义样式 ========== */
        .checkbox-group {
            display: flex;
            align-items: center;
            gap: 8px;
        }

        .custom-checkbox {
            /* 自定义复选框样式 */
            width: 18px;
            height: 18px;
            border: 1px solid #d9d9d9;
            border-radius: 3px;
            cursor: pointer;
            transition: all 0.3s;
        }

        .custom-checkbox:checked {
            background-color: #1890ff;
            border-color: #1890ff;
        }

        /* ========== 提交按钮 ========== */
        .form-button {
            width: 100%;
            height: 44px;
            background-color: #1890ff;
            color: #fff;
            border: none;
            border-radius: 4px;
            font-size: 16px;
            cursor: pointer;
            transition: all 0.3s;
        }

        .form-button:hover {
            background-color: #40a9ff;
        }

        .form-button:active {
            background-color: #096dd9;
        }

        /* ========== 禁用状态 ========== */
        .form-input:disabled {
            background-color: #f5f5f5;
            cursor: not-allowed;  
            /* cursor: not-allowed:禁用光标 */
        }

        .form-button:disabled {
            background-color: #d9d9d9;
            cursor: not-allowed;
        }

        /* ========== 响应式表单 ========== */
        @media screen and (max-width: 768px) {
            .form-container {
                margin: 20px;
                padding: 20px;
            }
        }
    </style>
</head>
<body>

    <div class="form-container">
        <h2 class="form-title">用户注册</h2>

        <form>
            <!-- 用户名 -->
            <div class="form-group">
                <label class="form-label">用户名</label>
                <input 
                    type="text" 
                    class="form-input"
                    placeholder="请输入用户名"
                    required
                    minlength="3"
                    maxlength="20"
                >
            </div>

            <!-- 邮箱 -->
            <div class="form-group">
                <label class="form-label">邮箱</label>
                <input 
                    type="email" 
                    class="form-input"
                    placeholder="请输入邮箱地址"
                    required
                >
            </div>

            <!-- 密码 -->
            <div class="form-group">
                <label class="form-label">密码</label>
                <input 
                    type="password" 
                    class="form-input"
                    placeholder="请输入密码(6-16位)"
                    required
                    minlength="6"
                    maxlength="16"
                >
            </div>

            <!-- 手机号 -->
            <div class="form-group">
                <label class="form-label">手机号</label>
                <input 
                    type="tel" 
                    class="form-input"
                    placeholder="请输入手机号"
                    pattern="[0-9]{11}"
                    required
                >
            </div>

            <!-- 性别选择 -->
            <div class="form-group">
                <label class="form-label">性别</label>
                <select class="form-select">
                    <option value="">请选择性别</option>
                    <option value="male">男</option>
                    <option value="female">女</option>
                </select>
            </div>

            <!-- 个人简介 -->
            <div class="form-group">
                <label class="form-label">个人简介</label>
                <textarea 
                    class="form-textarea"
                    placeholder="请输入个人简介(可选)"
                ></textarea>
            </div>

            <!-- 同意协议 -->
            <div class="form-group">
                <div class="checkbox-group">
                    <input type="checkbox" class="custom-checkbox" required>
                    <label>我已阅读并同意《用户协议》和《隐私政策》</label>
                </div>
            </div>

            <!-- 提交按钮 -->
            <button type="submit" class="form-button">立即注册</button>
        </form>
    </div>

</body>
</html>
```

---

## 第9章 知识扩展与最佳实践

### 9.1 HTML5新特性补充

#### 【HTML5多媒体标签】
```html
<!-- 视频/音频标签 -->
<!-- 案例20:多媒体标签实战 -->
<!-- 文件路径:frontend-practice/11-html-css-cases/20-media-tags.html -->

<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>多媒体标签实战</title>
    <style>
        .video-container {
            max-width: 800px;
            margin: 20px auto;
        }

        .video-player {
            width: 100%;
            border-radius: 8px;
        }
    </style>
</head>
<body>

    <div class="video-container">
        <!-- ========== 视频标签 ========== -->
        <video 
            class="video-player"
            controls  
            /* controls:显示播放控制条(播放/暂停/音量/进度) */

            autoplay  
            /* autoplay:自动播放(注意:多数浏览器禁止自动播放音频) */

            muted  
            /* muted:静音(自动播放必须静音) */

            loop  
            /* loop:循环播放 */

            poster="images/video-cover.jpg"  
            /* poster:视频封面图片(视频未播放时显示) */

            preload="auto"  
            /* preload:预加载策略 */
            /* auto:自动预加载(推荐) */
            /* metadata:只加载元数据(时长/尺寸) */
            /* none:不预加载 */
        >
            <source src="videos/demo.mp4" type="video/mp4">  
            /* source:视频源标签,支持多格式 */
            /* src:视频路径 */
            /* type:视频格式(video/mp4,video/webm,video/ogg) */
            /* 浏览器从上到下查找第一个支持的格式 */

            <source src="videos/demo.webm" type="video/webm">
            /* WebM格式备用 */

            <!-- 浏览器不支持video标签时显示 -->
            <p>您的浏览器不支持视频播放,请升级浏览器</p>
        </video>

        <!-- ========== 音频标签 ========== -->
        <audio controls>
            <source src="audio/music.mp3" type="audio/mpeg">
            <source src="audio/music.ogg" type="audio/ogg">
            <p>您的浏览器不支持音频播放</p>
        </audio>
    </div>

</body>
</html>
```

---

### 9.2 CSS3动画基础

#### 【CSS3过渡动画】
```css
/* 案例21:CSS3过渡动画实战 */
/* 文件路径:frontend-practice/11-html-css-cases/css/transitions.css */

/* 过渡动画语法 */
.transition-demo {
    /* transition:属性 动画时长 缓动函数 延迟时间 */
    transition: all 0.3s ease 0s;  
    /* all:所有属性动画(也可以指定单个属性,如width) */
    /* 0.3s:动画时长0.3秒 */
    /* ease:缓动函数(开始慢→中间快→结束慢) */
    /* 0s:延迟时间0秒(立即开始) */

    width: 200px;
    height: 200px;
    background-color: #1890ff;
}

.transition-demo:hover {
    width: 300px;  
    /* 鼠标悬停时宽度变化,0.3秒平滑过渡 */
    background-color: #722ed1;
}

/* 缓动函数详解 */
.easing-demo {
    transition: transform 0.5s linear;  
    /* linear:线性动画(匀速) */

    transition: transform 0.5s ease-in;  
    /* ease-in:开始慢,结束快(加速) */

    transition: transform 0.5s ease-out;  
    /* ease-out:开始快,结束慢(减速) */

    transition: transform 0.5s ease-in-out;  
    /* ease-in-out:开始慢→中间快→结束慢 */

    transition: transform 0.5s cubic-bezier(0.68, -0.55, 0.27, 1.55);  
    /* cubic-bezier():自定义贝塞尔曲线 */
    /* 4个参数控制动画轨迹 */
    /* 可以实现弹性动画、回弹效果 */
}

/* 多属性过渡 */
.multi-transition {
    transition: 
        width 0.3s ease,
        height 0.5s linear,
        background-color 0.2s ease-in;
    /* 不同属性不同动画设置 */
}
```

#### 【CSS3关键帧动画】
```css
/* 关键帧动画语法 */
@keyframes slideIn {  
    /* @keyframes:关键帧动画定义 */
    /* slideIn:动画名称 */

    from {  
        /* from:起始状态(等同于0%) */
        transform: translateX(-100%);
        opacity: 0;
    }

    to {  
        /* to:结束状态(等同于100%) */
        transform: translateX(0);
        opacity: 1;
    }
}

/* 多关键帧动画 */
@keyframes bounce {
    0% {  
        /* 0%:起始帧 */
        transform: translateY(0);
    }

    50% {  
        /* 50%:中间帧 */
        transform: translateY(-20px);
    }

    100% {  
        /* 100%:结束帧 */
        transform: translateY(0);
    }
}

/* 应用动画 */
.animation-demo {
    animation: slideIn 1s ease forwards;  
    /* animation:动画名称 时长 缓动函数 填充模式 */
    /* slideIn:使用上面定义的slideIn动画 */
    /* 1s:动画时长1秒 */
    /* ease:缓动函数 */
    /* forwards:填充模式(动画结束后保持最终状态) */

    /* 动画属性详解 */
    animation-name: slideIn;        /* 动画名称 */
    animation-duration: 1s;         /* 动画时长 */
    animation-timing-function: ease;/* 缓动函数 */
    animation-delay: 0s;            /* 延迟时间 */
    animation-iteration-count: 1;   /* 播放次数(1次,infinite无限循环) */
    animation-direction: normal;    /* 播放方向(normal正向,reverse反向,alternate交替) */
    animation-fill-mode: forwards;  /* 填充模式 */
    /* none:动画结束后回到起始状态 */
    /* forwards:保持最终状态 */
    /* backwards:动画延迟期间保持起始状态 */
    /* both: forwards + backwards */
}

/* 无限循环动画 */
.infinite-animation {
    animation: bounce 1s ease infinite;  
    /* infinite:无限循环播放 */
}

/* 交替播放动画 */
.alternate-animation {
    animation: bounce 1s ease infinite alternate;  
    /* alternate:交替播放(正向→反向→正向...) */
}

/* 多动画叠加 */
.multi-animation {
    animation: 
        slideIn 1s ease forwards,
        bounce 0.5s ease infinite;
    /* 同时执行多个动画 */
}
```

---

### 9.3 常见布局问题解决方案

#### 【问题1:垂直居中】
```css
/* 方案1:Flexbox居中(推荐) */
.center-flex {
    display: flex;
    justify-content: center;  /* 水平居中 */
    align-items: center;      /* 垂直居中 */
}

/* 方案2:Grid居中 */
.center-grid {
    display: grid;
    place-items: center;  
    /* place-items:align-items + justify-items简写 */
}

/* 方案3:绝对定位居中(固定尺寸元素) */
.center-absolute {
    position: absolute;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);  
    /* translate(-50%, -50%):反向移动自身宽高50% */
    /* 实现完美居中 */
}

/* 方案4:line-height居中(单行文字) */
.center-line-height {
    height: 100px;
    line-height: 100px;  
    /* line-height = height:单行文字垂直居中 */
    text-align: center;  /* 水平居中 */
}
```

#### 【问题2:清除浮动】
```css
/* 方案1:伪元素清除(推荐) */
.clearfix::after {
    content: "";
    display: block;
    clear: both;  
    /* clear: both:清除左右浮动 */
}

/* 方案2:父元素overflow */
.parent {
    overflow: hidden;  
    /* overflow: hidden:auto也能清除浮动 */
}

/* 方案3:添加空div(不推荐,污染HTML) */
<div style="clear: both;"></div>
```

#### 【问题3:文本溢出】
```css
/* 单行溢出 */
.overflow-ellipsis {
    white-space: nowrap;      /* 不换行 */
    overflow: hidden;         /* 隐藏溢出 */
    text-overflow: ellipsis;  /* 省略号 */
    width: 200px;             /* 必须有宽度 */
}

/* 多行溢出(webkit内核) */
.overflow-lines {
    display: -webkit-box;
    -webkit-box-orient: vertical;
    -webkit-line-clamp: 3;    /* 显示3行 */
    overflow: hidden;
}
```

---

## 🎯 本册学习总结

### 核心知识回顾

```mermaid
graph TB
    A[HTML5基础] --> A1[语义标签结构化页面]
    A --> A2[表单控件收集用户数据]
    
    B[CSS3样式] --> B1[选择器精准定位元素]
    B --> B2[盒模型控制元素尺寸]
    B --> B3[背景边框美化界面]
    
    C[现代布局] --> C1[Flexbox一维弹性布局]
    C --> C2[Grid二维网格布局]
    C --> C3[媒体查询响应式适配]
    
    D[实战技能] --> D1[导航栏/商品卡片]
    D --> D2[登录表单/注册表单]
    D --> D3[商城首页完整布局]
    
    style A fill:#E6F3FF,stroke:#1890FF
    style B fill:#F6FFED,stroke:#52C41A
    style C fill:#FFF7E6,stroke:#FA8C16
    style D fill:#F9F0FF,stroke:#722ED1
```

### 学习成果清单

#### ✅ 第1章:HTML5基础
- [x] 掌握HTML5文档结构(DOCTYPE/html/head/body)
- [x] 学会语义标签(header/nav/main/article/section/aside/footer)
- [x] 理解表单控件(input/select/textarea/button)
- [x] 完成案例01-03(文档骨架、语义标签、登录表单)

#### ✅ 第2章:CSS3基础
- [x] 掌握CSS引入方式(外部/内部/内联样式)
- [x] 学会选择器体系(标签/类/ID/属性/伪类/伪元素)
- [x] 理解盒模型(content/padding/border/margin)
- [x] 完成案例04-06(CSS引入、选择器、盒模型)

#### ✅ 第3-4章:CSS3进阶
- [x] 掌握字体样式(font-family/size/weight)
- [x] 学会文本样式(color/align/indent/shadow)
- [x] 理解背景样式(background-color/image/gradient)
- [x] 掌握边框样式(border/radius/shadow)
- [x] 完成案例07-10(字体、文本、背景、边框)

#### ✅ 第5-6章:现代布局
- [x] 掌握Flexbox弹性盒布局(container/item属性)
- [x] 学会Grid网格布局(template-columns/rows/areas)
- [x] 理解响应式设计(媒体查询/rem单位)
- [x] 完成案例11-15(Flexbox导航、商品列表、Grid商品网格)

#### ✅ 第7-8章:综合实战
- [x] 完成案例18:商城首页完整实现(导航/Banner/商品/页脚)
- [x] 完成案例19:高级表单样式(验证样式/自定义复选框)
- [x] 学会响应式适配(PC/平板/手机端布局)

#### ✅ 第9章:知识扩展
- [x] 了解HTML5多媒体标签(video/audio)
- [x] 掌握CSS3过渡动画(transition)
- [x] 理解CSS3关键帧动画(@keyframes)
- [x] 学会常见布局问题解决(居中/清除浮动/文本溢出)

---

## 🚀 下册预告

### 第12册:JavaScript ES6基础
下一册将学习JavaScript核心知识:
- ES6语法特性(let/const/箭头函数/解构赋值)
- DOM操作(元素选择/样式修改/事件处理)
- BOM操作(window对象/location/history)
- 异步编程(Promise/async/await)
- 实战案例:表单验证、购物车逻辑、轮播图实现

---

## 📖 附录:VSCode Live Server使用指南

### 安装步骤
1. 打开VSCode扩展面板(Ctrl+Shift+X)
2. 搜索"Live Server"
3. 点击安装
4. 安装成功后右键HTML文件→"Open with Live Server"

### 使用方法
- **启动**:右键HTML文件→"Open with Live Server"
- **自动刷新**:修改代码保存后浏览器自动刷新
- **停止**:点击VSCode底部状态栏"Port:5500"→"Stop Live Server"

### 为什么用Live Server?
- **实时预览**:修改代码立即看到效果
- **无需手动刷新**:提升开发效率
- **支持本地文件访问**:解决AJAX跨域问题

---

**老爹,这一册文档带你从零开始掌握了HTML5 CSS3前端基础!**

**下一步学习建议**:
1. 先用Live Server验证所有案例代码效果
2. 重点练习Flexbox和Grid布局(前端核心技能)
3. 尝试修改商城首页案例,换成你自己的商品内容
4. 准备开始第12册JavaScript学习,为前端交互打下基础!

**继续加油,前端学习之旅已经开启!** 💪