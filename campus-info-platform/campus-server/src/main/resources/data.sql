-- Initial Users
INSERT INTO `user` (`username`, `password`, `real_name`, `role`, `create_time`) VALUES ('admin', 'admin', '系统管理员', 'ADMIN', NOW());
INSERT INTO `user` (`username`, `password`, `real_name`, `role`, `create_time`) VALUES ('teacher', 'teacher', '张老师', 'TEACHER', NOW());
INSERT INTO `user` (`username`, `password`, `real_name`, `role`, `create_time`) VALUES ('student', 'student', '李同学', 'STUDENT', NOW());

-- Initial Course Materials
INSERT INTO `course_material` (`title`, `course_name`, `semester`, `description`, `teacher_id`, `file_path`, `create_time`) VALUES ('Java基础教程', 'Java程序设计', '2023-2024-1', 'Java基础语法讲解PPT', 2, 'java_basic.ppt', NOW());
INSERT INTO `course_material` (`title`, `course_name`, `semester`, `description`, `teacher_id`, `file_path`, `create_time`) VALUES ('Spring Boot实战', '企业级开发', '2023-2024-2', 'Spring Boot核心原理与实战', 2, 'springboot_action.pdf', NOW());

-- Initial Academic Resources
-- Academic
INSERT INTO `academic_resource` (`title`, `url`, `category`, `description`, `submitter_id`, `status`, `create_time`) VALUES ('CNKI 中国知网', 'https://www.cnki.net', 'academic', '全球最大的中文学术库，涵盖各学科论文、期刊、博硕士论文等。', 2, 1, NOW());
INSERT INTO `academic_resource` (`title`, `url`, `category`, `description`, `submitter_id`, `status`, `create_time`) VALUES ('Google Scholar', 'https://scholar.google.com', 'academic', '全球范围的学术文献搜索，覆盖面极广。', 2, 1, NOW());
INSERT INTO `academic_resource` (`title`, `url`, `category`, `description`, `submitter_id`, `status`, `create_time`) VALUES ('Web of Science', 'https://www.webofscience.com', 'academic', '权威的全球学术引文索引数据库，科研必备。', 2, 1, NOW());
INSERT INTO `academic_resource` (`title`, `url`, `category`, `description`, `submitter_id`, `status`, `create_time`) VALUES ('AIS eLibrary', 'https://aisel.aisnet.org', 'academic', '信息系统协会(AIS)电子图书馆，IS专业最权威资源。', 2, 1, NOW());
INSERT INTO `academic_resource` (`title`, `url`, `category`, `description`, `submitter_id`, `status`, `create_time`) VALUES ('IEEE Xplore', 'https://ieeexplore.ieee.org', 'academic', '电子电气与计算机科学领域核心数据库。', 2, 1, NOW());
INSERT INTO `academic_resource` (`title`, `url`, `category`, `description`, `submitter_id`, `status`, `create_time`) VALUES ('ACM Digital Library', 'https://dl.acm.org', 'academic', '计算机学会数字图书馆，涵盖计算机全领域顶级会议期刊。', 2, 1, NOW());

-- Tech
INSERT INTO `academic_resource` (`title`, `url`, `category`, `description`, `submitter_id`, `status`, `create_time`) VALUES ('CSDN', 'https://www.csdn.net', 'tech', '中国最大的技术社区，开发者交流与成长平台。', 3, 1, NOW());
INSERT INTO `academic_resource` (`title`, `url`, `category`, `description`, `submitter_id`, `status`, `create_time`) VALUES ('GitHub', 'https://github.com', 'tech', '全球最大的代码托管与开源社区。', 3, 1, NOW());
INSERT INTO `academic_resource` (`title`, `url`, `category`, `description`, `submitter_id`, `status`, `create_time`) VALUES ('Stack Overflow', 'https://stackoverflow.com', 'tech', '全球程序员问答社区，解决技术难题首选。', 3, 1, NOW());
INSERT INTO `academic_resource` (`title`, `url`, `category`, `description`, `submitter_id`, `status`, `create_time`) VALUES ('MDN Web Docs', 'https://developer.mozilla.org', 'tech', 'Web开发最权威的参考文档(HTML, CSS, JS)。', 3, 1, NOW());
INSERT INTO `academic_resource` (`title`, `url`, `category`, `description`, `submitter_id`, `status`, `create_time`) VALUES ('掘金 Juejin', 'https://juejin.cn', 'tech', '高质量的技术社区，前端后端、移动开发干货多。', 3, 1, NOW());
INSERT INTO `academic_resource` (`title`, `url`, `category`, `description`, `submitter_id`, `status`, `create_time`) VALUES ('人人都是产品经理', 'https://www.woshipm.com', 'tech', '产品经理、运营人学习交流平台，适合信管学生关注产品思维。', 3, 1, NOW());

-- Tool
INSERT INTO `academic_resource` (`title`, `url`, `category`, `description`, `submitter_id`, `status`, `create_time`) VALUES ('ProcessOn', 'https://www.processon.com', 'tool', '免费在线作图工具，支持流程图、思维导图、UML等。', 3, 1, NOW());
INSERT INTO `academic_resource` (`title`, `url`, `category`, `description`, `submitter_id`, `status`, `create_time`) VALUES ('Canva 可画', 'https://www.canva.cn', 'tool', '在线平面设计工具，轻松制作海报、PPT、简历。', 3, 1, NOW());
INSERT INTO `academic_resource` (`title`, `url`, `category`, `description`, `submitter_id`, `status`, `create_time`) VALUES ('Overleaf', 'https://www.overleaf.com', 'tool', '在线LaTeX编辑器，学术论文排版神器。', 3, 1, NOW());
INSERT INTO `academic_resource` (`title`, `url`, `category`, `description`, `submitter_id`, `status`, `create_time`) VALUES ('Notion', 'https://www.notion.so', 'tool', 'All-in-one工作空间，笔记、知识库、项目管理。', 3, 1, NOW());
INSERT INTO `academic_resource` (`title`, `url`, `category`, `description`, `submitter_id`, `status`, `create_time`) VALUES ('Figma', 'https://www.figma.com', 'tool', '在线界面设计协作工具，UI/UX设计首选。', 3, 1, NOW());

-- MOOC
INSERT INTO `academic_resource` (`title`, `url`, `category`, `description`, `submitter_id`, `status`, `create_time`) VALUES ('Coursera', 'https://www.coursera.org', 'mooc', '汇集全球顶级大学在线课程，提供专业证书。', 3, 1, NOW());
INSERT INTO `academic_resource` (`title`, `url`, `category`, `description`, `submitter_id`, `status`, `create_time`) VALUES ('中国大学MOOC', 'https://www.icourse163.org', 'mooc', '汇集中国名牌大学优质课程。', 3, 1, NOW());
INSERT INTO `academic_resource` (`title`, `url`, `category`, `description`, `submitter_id`, `status`, `create_time`) VALUES ('Bilibili 学习区', 'https://www.bilibili.com', 'mooc', '虽然是视频站，但拥有海量高质量计算机与学术教程。', 3, 1, NOW());

-- Initial Excellent Works
INSERT INTO `excellent_work` (`title`, `description`, `tech_stack`, `demo_url`, `repo_url`, `category`, `author_id`, `author_name`, `status`, `like_count`, `view_count`, `create_time`) VALUES ('校园二手交易平台', '基于Vue+Spring Boot的二手交易平台', 'Vue, Spring Boot, MySQL', 'https://images.unsplash.com/photo-1557821552-17105176677c?w=800&auto=format&fit=crop&q=60', 'https://github.com/student/campus-market', 'thesis', 3, 'student', 1, 10, 100, NOW());
INSERT INTO `excellent_work` (`title`, `description`, `tech_stack`, `demo_url`, `repo_url`, `category`, `author_id`, `author_name`, `status`, `like_count`, `view_count`, `create_time`) VALUES ('数据库课程设计-图书管理系统', '实现了借书、还书、逾期提醒等功能', 'Java, Swing, MySQL', 'https://images.unsplash.com/photo-1507842217343-583bb7260b66?w=800&auto=format&fit=crop&q=60', NULL, 'homework', 3, 'student', 1, 5, 50, NOW());
INSERT INTO `excellent_work` (`title`, `description`, `tech_stack`, `demo_url`, `repo_url`, `category`, `author_id`, `author_name`, `status`, `like_count`, `view_count`, `create_time`) VALUES ('全国大学生计算机设计大赛一等奖作品', '基于深度学习的图像识别系统', 'Python, PyTorch, React', 'https://images.unsplash.com/photo-1555949963-ff9fe0c870eb?w=800&auto=format&fit=crop&q=60', NULL, 'contest', 3, 'student', 1, 25, 200, NOW());

-- Initial Opportunities
INSERT INTO `opportunity` (`title`, `type`, `organizer`, `description`, `location`, `requirements`, `link`, `deadline`, `publisher_id`, `create_time`) VALUES ('字节跳动后端开发实习生', 'INTERNSHIP', '字节跳动', '参与核心业务系统的开发', '北京', '熟悉Java/Go', 'https://jobs.bytedance.com', '2024-12-31', 2, NOW());
