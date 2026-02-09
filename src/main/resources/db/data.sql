-- ============================================================
-- classicsage-platform data.sql
-- 四大名著人物关系数据初始化（核心数据）
-- 完整三元组数据（约 750 条）可通过 RabbitMQ kg.import.queue 异步导入接口补充
-- ============================================================

SET NAMES utf8mb4;

-- ============================================================
-- 1. 书籍元数据
-- ============================================================
INSERT IGNORE INTO `t_book` (`code`, `name`, `author`, `description`, `sort_order`, `enabled`) VALUES
('SHUI', '水浒传', '施耐庵', '北宋末年宋江等一百单八将聚义梁山泊故事', 1, 1),
('HONG', '红楼梦', '曹雪芹', '贾府兴衰与宝黛爱情悲剧', 2, 1),
('SAN', '三国演义', '罗贯中', '东汉末年群雄逐鹿三分天下的历史演义', 3, 1),
('XI', '西游记', '吴承恩', '唐僧师徒西天取经的神魔小说', 4, 1),
('DIY', '用户自建图谱', '用户', '通过上传文本或输入书名生成的自定义图谱', 99, 1);

-- ============================================================
-- 2. 阵营字典 t_category
-- ============================================================
-- 水浒传 SHUI
INSERT IGNORE INTO `t_category` (`book_code`, `name`, `index_no`, `description`) VALUES
('SHUI', '天罡', 0, '36天罡星'),
('SHUI', '地煞', 1, '72地煞星'),
('SHUI', '朝廷', 2, '北宋朝廷势力'),
('SHUI', '祝家庄', 3, '祝家庄势力'),
('SHUI', '曾头市', 4, '曾头市势力'),
('SHUI', '大名府', 5, '大名府势力'),
('SHUI', '其他', 6, '其他势力');

-- 红楼梦 HONG
INSERT IGNORE INTO `t_category` (`book_code`, `name`, `index_no`, `description`) VALUES
('HONG', '贾家荣国府', 0, '贾家荣国府一脉'),
('HONG', '贾家宁国府', 1, '贾家宁国府一脉'),
('HONG', '王家', 2, '王家'),
('HONG', '史家', 3, '史家'),
('HONG', '薛家', 4, '薛家'),
('HONG', '其他', 5, '其他人物'),
('HONG', '林家', 6, '林家');

-- 三国演义 SAN
INSERT IGNORE INTO `t_category` (`book_code`, `name`, `index_no`, `description`) VALUES
('SAN', '魏国', 0, '曹魏阵营'),
('SAN', '蜀国', 1, '蜀汉阵营'),
('SAN', '吴国', 2, '东吴阵营'),
('SAN', '群雄', 3, '其他诸侯');

-- 西游记 XI
INSERT IGNORE INTO `t_category` (`book_code`, `name`, `index_no`, `description`) VALUES
('XI', '取经', 0, '取经团队'),
('XI', '天庭', 1, '天庭神仙'),
('XI', '妖魔鬼怪', 2, '妖魔'),
('XI', '朝廷', 3, '人间朝廷'),
('XI', '亲戚', 4, '取经人亲属'),
('XI', '其他', 5, '其他');

-- ============================================================
-- 3. 关系同义词字典 t_relation_synonym  (book_code = NULL 表示全局通用)
-- ============================================================
INSERT IGNORE INTO `t_relation_synonym` (`book_code`, `synonym`, `standard`) VALUES
(NULL, '哥哥', '兄弟'), (NULL, '弟弟', '兄弟'), (NULL, '兄长', '兄弟'), (NULL, '结拜兄弟', '兄弟'),
(NULL, '老婆', '妻'), (NULL, '夫人', '妻'), (NULL, '妻子', '妻'), (NULL, '娘子', '妻'),
(NULL, '老公', '夫'), (NULL, '相公', '夫'), (NULL, '丈夫', '夫'),
(NULL, '爸爸', '父亲'), (NULL, '爹', '父亲'), (NULL, '父', '父亲'), (NULL, '老爸', '父亲'),
(NULL, '妈妈', '母亲'), (NULL, '娘', '母亲'), (NULL, '母', '母亲'), (NULL, '老妈', '母亲'),
(NULL, '师傅', '师父'), (NULL, '老师', '师父'),
(NULL, '徒儿', '徒弟'), (NULL, '弟子', '徒弟'), (NULL, '学徒', '徒弟'), (NULL, '学生', '徒弟'),
(NULL, '爷爷', '爷爷'), (NULL, '祖父', '爷爷'),
(NULL, '奶奶', '奶奶'), (NULL, '祖母', '奶奶'),
(NULL, '外公', '外祖父'), (NULL, '外祖父', '外祖父'),
(NULL, '外婆', '外祖母'), (NULL, '外祖母', '外祖母'),
(NULL, '闺蜜', '朋友'), (NULL, '挚友', '朋友'), (NULL, '密友', '朋友'), (NULL, '好友', '朋友'),
(NULL, '仇人', '敌人'), (NULL, '死敌', '敌人'),
(NULL, '小妾', '妾'), (NULL, '侧室', '妾'),
(NULL, '义兄', '义兄弟'), (NULL, '义弟', '义兄弟'),
(NULL, '姐姐', '姐姐'), (NULL, '姊姊', '姐姐'),
(NULL, '表兄', '表兄妹'), (NULL, '表弟', '表兄妹'), (NULL, '表妹', '表兄妹'),
(NULL, '主公', '主公'),
(NULL, '下属', '下属'), (NULL, '手下', '下属'),
(NULL, '上级', '上级'), (NULL, '上司', '上级'),
(NULL, '丫环', '丫环'), (NULL, '丫头', '丫环');

-- ============================================================
-- 4. 人物表 t_person  (核心人物，按 book_code 分段)
-- ============================================================

-- ===== 水浒传人物（核心 50+） =====
INSERT IGNORE INTO `t_person` (`book_code`, `name`, `category`, `category_index`) VALUES
('SHUI','宋江','天罡',0),('SHUI','武松','天罡',0),('SHUI','李逵','天罡',0),('SHUI','晁盖','其他',6),
('SHUI','吴用','天罡',0),('SHUI','林冲','天罡',0),('SHUI','鲁智深','天罡',0),('SHUI','史进','天罡',0),
('SHUI','卢俊义','天罡',0),('SHUI','燕青','天罡',0),('SHUI','戴宗','天罡',0),('SHUI','花荣','天罡',0),
('SHUI','秦明','天罡',0),('SHUI','关胜','天罡',0),('SHUI','呼延灼','天罡',0),('SHUI','阮小二','天罡',0),
('SHUI','阮小五','天罡',0),('SHUI','阮小七','天罡',0),('SHUI','张顺','天罡',0),('SHUI','张横','天罡',0),
('SHUI','杨志','天罡',0),('SHUI','杨雄','天罡',0),('SHUI','石秀','天罡',0),('SHUI','李俊','天罡',0),
('SHUI','雷横','天罡',0),('SHUI','朱仝','天罡',0),('SHUI','董平','天罡',0),('SHUI','解珍','天罡',0),
('SHUI','解宝','天罡',0),('SHUI','张清','天罡',0),('SHUI','索超','天罡',0),('SHUI','徐宁','天罡',0),
('SHUI','张青','天罡',0),('SHUI','穆弘','天罡',0),('SHUI','刘唐','天罡',0),
('SHUI','宋清','地煞',1),('SHUI','燕顺','地煞',1),('SHUI','王英','地煞',1),('SHUI','孔明','地煞',1),
('SHUI','孔亮','地煞',1),('SHUI','黄信','地煞',1),('SHUI','汤隆','地煞',1),('SHUI','朱贵','地煞',1),
('SHUI','施恩','地煞',1),('SHUI','孙二娘','地煞',1),('SHUI','曹正','地煞',1),('SHUI','李忠','地煞',1),
('SHUI','周通','地煞',1),('SHUI','朱武','地煞',1),('SHUI','陈达','地煞',1),('SHUI','杨春','地煞',1),
('SHUI','顾大嫂','地煞',1),('SHUI','孙新','地煞',1),('SHUI','孙立','地煞',1),('SHUI','扈三娘','地煞',1),
('SHUI','时迁','地煞',1),('SHUI','白胜','地煞',1),('SHUI','穆春','地煞',1),('SHUI','童威','地煞',1),
('SHUI','童猛','地煞',1),('SHUI','凌振','地煞',1),('SHUI','韩滔','地煞',1),('SHUI','萧让','地煞',1),
('SHUI','金大坚','地煞',1),('SHUI','安道全','地煞',1),
('SHUI','高俅','朝廷',2),('SHUI','蔡京','朝廷',2),('SHUI','童贯','朝廷',2),('SHUI','陆谦','朝廷',2),
('SHUI','高廉','朝廷',2),('SHUI','梁中书','朝廷',2),('SHUI','宿元景','朝廷',2),
('SHUI','祝朝奉','祝家庄',3),('SHUI','祝龙','祝家庄',3),('SHUI','祝虎','祝家庄',3),('SHUI','祝彪','祝家庄',3),
('SHUI','栾廷玉','祝家庄',3),('SHUI','史文恭','曾头市',4),('SHUI','李固','大名府',5),
('SHUI','王伦','其他',6),('SHUI','王进','其他',6),('SHUI','郑屠','其他',6),('SHUI','蒋门神','其他',6),
('SHUI','田虎','其他',6),('SHUI','王庆','其他',6),('SHUI','方腊','其他',6);

-- ===== 红楼梦人物（核心 50+） =====
INSERT IGNORE INTO `t_person` (`book_code`, `name`, `category`, `category_index`) VALUES
('HONG','贾宝玉','贾家荣国府',0),('HONG','贾政','贾家荣国府',0),('HONG','贾赦','贾家荣国府',0),
('HONG','贾琏','贾家荣国府',0),('HONG','贾环','贾家荣国府',0),('HONG','贾珠','贾家荣国府',0),
('HONG','贾兰','贾家荣国府',0),('HONG','贾元春','贾家荣国府',0),('HONG','贾迎春','贾家荣国府',0),
('HONG','贾探春','贾家荣国府',0),('HONG','贾惜春','贾家宁国府',1),('HONG','贾代善','贾家荣国府',0),
('HONG','贾源','贾家荣国府',0),('HONG','贾敏','贾家荣国府',0),('HONG','邢夫人','贾家荣国府',0),
('HONG','赵姨娘','贾家荣国府',0),('HONG','李纨','贾家荣国府',0),('HONG','袭人','贾家荣国府',0),
('HONG','晴雯','贾家荣国府',0),('HONG','麝月','贾家荣国府',0),('HONG','秋纹','贾家荣国府',0),
('HONG','鸳鸯','贾家荣国府',0),('HONG','紫鹃','贾家荣国府',0),('HONG','金钏','贾家荣国府',0),
('HONG','玉钏儿','贾家荣国府',0),('HONG','金钏儿','贾家荣国府',0),('HONG','秋桐','贾家荣国府',0),
('HONG','巧姐','贾家荣国府',0),
('HONG','贾珍','贾家宁国府',1),('HONG','贾蓉','贾家宁国府',1),('HONG','贾敬','贾家宁国府',1),
('HONG','贾代化','贾家宁国府',1),('HONG','贾演','贾家宁国府',1),('HONG','尤氏','贾家宁国府',1),
('HONG','秦可卿','贾家宁国府',1),('HONG','尤二姐','贾家宁国府',1),('HONG','尤三姐','贾家宁国府',1),
('HONG','焦大','贾家宁国府',1),('HONG','瑞珠','贾家宁国府',1),('HONG','宝珠','贾家宁国府',1),
('HONG','入画','贾家宁国府',1),('HONG','佩凤','贾家宁国府',1),('HONG','偕鸾','贾家宁国府',1),
('HONG','贾蔷','贾家宁国府',1),
('HONG','王夫人','王家',2),('HONG','王熙凤','王家',2),('HONG','薛姨妈','王家',2),('HONG','王子腾','王家',2),
('HONG','贾母','史家',3),('HONG','史湘云','史家',3),
('HONG','薛宝钗','薛家',4),('HONG','薛蟠','薛家',4),('HONG','薛蝌','薛家',4),('HONG','薛宝琴','薛家',4),
('HONG','夏金桂','薛家',4),('HONG','邢岫烟','其他',5),('HONG','莺儿','其他',5),
('HONG','林如海','林家',6),('HONG','林黛玉','林家',6),('HONG','雪雁','贾家荣国府',0),
('HONG','妙玉','其他',5),('HONG','刘姥姥','其他',5),('HONG','贾雨村','其他',5),('HONG','甄士隐','其他',5),
('HONG','香菱','其他',5),('HONG','蒋玉菡','其他',5),('HONG','柳湘莲','其他',5),('HONG','秦钟','其他',5),
('HONG','秦邦业','其他',5),('HONG','智能儿','其他',5),('HONG','茗烟','贾家荣国府',0),
('HONG','芳官','贾家荣国府',0),('HONG','藕官','其他',5),('HONG','龄官','其他',5),
('HONG','宝蟾','其他',5),('HONG','坠儿','贾家荣国府',0),('HONG','四儿','贾家荣国府',0),
('HONG','柳五儿','贾家荣国府',0),('HONG','彩云','贾家荣国府',0),('HONG','彩霞','贾家荣国府',0),
('HONG','孙绍祖','其他',5);

-- ===== 三国演义人物（核心 60+） =====
INSERT IGNORE INTO `t_person` (`book_code`, `name`, `category`, `category_index`) VALUES
('SAN','曹操','魏国',0),('SAN','曹丕','魏国',0),('SAN','曹植','魏国',0),('SAN','曹昂','魏国',0),
('SAN','曹仁','魏国',0),('SAN','曹纯','魏国',0),('SAN','曹真','魏国',0),('SAN','曹爽','魏国',0),
('SAN','曹嵩','魏国',0),('SAN','卞氏','魏国',0),('SAN','刘氏','魏国',0),('SAN','邹氏','魏国',0),
('SAN','清河公主','魏国',0),('SAN','夏侯惇','魏国',0),('SAN','夏侯渊','魏国',0),('SAN','夏侯楙','魏国',0),
('SAN','张辽','魏国',0),('SAN','张郃','魏国',0),('SAN','徐晃','魏国',0),('SAN','乐进','魏国',0),
('SAN','于禁','魏国',0),('SAN','典韦','魏国',0),('SAN','许褚','魏国',0),('SAN','庞德','魏国',0),
('SAN','荀彧','魏国',0),('SAN','荀攸','魏国',0),('SAN','郭嘉','魏国',0),('SAN','贾诩','魏国',0),
('SAN','程昱','魏国',0),('SAN','司马懿','魏国',0),('SAN','司马师','魏国',0),('SAN','司马昭','魏国',0),
('SAN','司马炎','魏国',0),('SAN','邓艾','魏国',0),('SAN','钟会','魏国',0),('SAN','蔡瑁','魏国',0),
('SAN','蒯越','魏国',0),
('SAN','刘备','蜀国',1),('SAN','关羽','蜀国',1),('SAN','张飞','蜀国',1),('SAN','张苞','蜀国',1),
('SAN','关兴','蜀国',1),('SAN','关平','蜀国',1),('SAN','刘禅','蜀国',1),('SAN','甘氏','蜀国',1),
('SAN','糜氏','蜀国',1),('SAN','糜竺','蜀国',1),('SAN','糜芳','蜀国',1),('SAN','诸葛亮','蜀国',1),
('SAN','诸葛瞻','蜀国',1),('SAN','黄月英','蜀国',1),('SAN','姜维','蜀国',1),('SAN','马超','蜀国',1),
('SAN','马良','蜀国',1),('SAN','马谡','蜀国',1),('SAN','赵云','蜀国',1),('SAN','黄忠','蜀国',1),
('SAN','魏延','蜀国',1),('SAN','庞统','蜀国',1),('SAN','法正','蜀国',1),('SAN','蒋琬','蜀国',1),
('SAN','徐庶','蜀国',1),('SAN','沙摩柯','蜀国',1),
('SAN','孙坚','吴国',2),('SAN','孙策','吴国',2),('SAN','孙权','吴国',2),('SAN','孙韶','吴国',2),
('SAN','孙尚香','吴国',2),('SAN','孙氏','吴国',2),('SAN','吴国太','吴国',2),('SAN','大乔','吴国',2),
('SAN','小乔','吴国',2),('SAN','周瑜','吴国',2),('SAN','陆逊','吴国',2),('SAN','鲁肃','吴国',2),
('SAN','吕蒙','吴国',2),('SAN','张昭','吴国',2),('SAN','太史慈','吴国',2),('SAN','甘宁','吴国',2),
('SAN','黄盖','吴国',2),('SAN','韩当','吴国',2),('SAN','程普','吴国',2),('SAN','周泰','吴国',2),
('SAN','凌统','吴国',2),('SAN','蒋钦','吴国',2),('SAN','徐盛','吴国',2),('SAN','丁奉','吴国',2),
('SAN','诸葛瑾','吴国',2),
('SAN','吕布','群雄',3),('SAN','貂蝉','群雄',3),('SAN','董卓','群雄',3),('SAN','王允','群雄',3),
('SAN','丁原','群雄',3),('SAN','袁绍','群雄',3),('SAN','袁术','群雄',3),('SAN','袁谭','群雄',3),
('SAN','袁熙','群雄',3),('SAN','袁尚','群雄',3),('SAN','张角','群雄',3),('SAN','张宝','群雄',3),
('SAN','张梁','群雄',3),('SAN','刘协','群雄',3),('SAN','刘辩','群雄',3),('SAN','刘表','群雄',3),
('SAN','蔡氏','群雄',3),('SAN','黄祖','群雄',3),('SAN','文聘','群雄',3),('SAN','卢植','群雄',3),
('SAN','公孙瓒','群雄',3),('SAN','公孙越','群雄',3),('SAN','马腾','群雄',3),('SAN','韩遂','群雄',3),
('SAN','张绣','群雄',3),('SAN','吕伯奢','群雄',3),('SAN','陈宫','群雄',3),('SAN','高顺','群雄',3),
('SAN','黄承彦','蜀国',1),('SAN','庞德公','群雄',3),('SAN','刘胜','群雄',3),('SAN','刘启','群雄',3),
('SAN','孟获','群雄',3),('SAN','祝融','蜀国',1);

-- ===== 西游记人物（核心 50+） =====
INSERT IGNORE INTO `t_person` (`book_code`, `name`, `category`, `category_index`) VALUES
('XI','唐僧','取经',0),('XI','孙悟空','取经',0),('XI','猪八戒','取经',0),('XI','沙僧','取经',0),
('XI','白龙马','取经',0),
('XI','金蝉子','亲戚',4),('XI','陈光蕊','亲戚',4),('XI','殷温娇','亲戚',4),('XI','法明和尚','亲戚',4),
('XI','殷开山','亲戚',4),('XI','卵二姐','亲戚',4),('XI','高翠兰','亲戚',4),('XI','高太公','亲戚',4),
('XI','高香兰','亲戚',4),('XI','高玉兰','亲戚',4),('XI','敖摩昂太子','亲戚',4),
('XI','菩提老祖','天庭',1),('XI','观音菩萨','天庭',1),('XI','如来','天庭',1),('XI','太上老君','天庭',1),
('XI','文殊菩萨','天庭',1),('XI','普贤菩萨','天庭',1),('XI','灵吉菩萨','天庭',1),('XI','弥勒佛','天庭',1),
('XI','毗蓝婆菩萨','天庭',1),('XI','太乙救苦天尊','天庭',1),('XI','南极寿星','天庭',1),
('XI','东来佛祖笑和尚','天庭',1),('XI','西海龙王','天庭',1),('XI','西海龙母','天庭',1),
('XI','嫦娥','其他',5),('XI','后羿','其他',5),('XI','昴日星官','天庭',1),('XI','天蓬元帅','天庭',1),
('XI','卷帘大将','天庭',1),('XI','哪吒','其他',5),('XI','李靖','其他',5),('XI','木吒','其他',5),
('XI','金吒','其他',5),
('XI','牛魔王','妖魔鬼怪',2),('XI','铁扇公主','妖魔鬼怪',2),('XI','红孩儿','妖魔鬼怪',2),
('XI','玉面公主','其他',5),('XI','蛟魔王','妖魔鬼怪',2),('XI','鹏魔王','妖魔鬼怪',2),
('XI','狮驼王','妖魔鬼怪',2),('XI','猕猴王','妖魔鬼怪',2),('XI','禺狨王','妖魔鬼怪',2),
('XI','镇元子','妖魔鬼怪',2),('XI','黑风怪','妖魔鬼怪',2),('XI','黄风怪','妖魔鬼怪',2),
('XI','黄毛貂鼠','妖魔鬼怪',2),('XI','金角','妖魔鬼怪',2),('XI','银角','妖魔鬼怪',2),
('XI','九尾狐狸','妖魔鬼怪',2),('XI','狐阿七','妖魔鬼怪',2),('XI','鼍龙怪','妖魔鬼怪',2),
('XI','灵感大王','妖魔鬼怪',2),('XI','独角兕大王','妖魔鬼怪',2),('XI','金毛犼','妖魔鬼怪',2),
('XI','黄眉道童','其他',5),('XI','百眼魔君','妖魔鬼怪',2),('XI','青狮','妖魔鬼怪',2),
('XI','白象','妖魔鬼怪',2),('XI','大鹏金翅雕','妖魔鬼怪',2),('XI','九头狮子','妖魔鬼怪',2),
('XI','玉兔精','妖魔鬼怪',2),('XI','白鹿精','妖魔鬼怪',2),('XI','黄眉大王','妖魔鬼怪',2),
('XI','西海龙女','其他',5),('XI','正元龙','其他',5),('XI','二十四路诸天','其他',5),
('XI','守山大神','其他',5),('XI','善财童子','其他',5),('XI','捧珠龙女','其他',5),
('XI','李世民','朝廷',3),('XI','李渊','朝廷',3),('XI','李建成','朝廷',3),('XI','李元吉','朝廷',3),
('XI','王珪','朝廷',3),('XI','秦琼','朝廷',3),('XI','萧瑀','朝廷',3),('XI','傅奕','朝廷',3),
('XI','魏征','朝廷',3),('XI','李玉英','朝廷',3),('XI','房玄龄','朝廷',3),('XI','杜如晦','朝廷',3),
('XI','徐世绩','朝廷',3),('XI','徐茂公','朝廷',3),('XI','许敬宗','朝廷',3),('XI','马三宝','朝廷',3),
('XI','段志贤','朝廷',3),('XI','程咬金','朝廷',3),('XI','虞世南','朝廷',3),('XI','张道源','朝廷',3),
('XI','张士衡','朝廷',3),
('XI','寇洪','其他',5),('XI','寇梁','其他',5),('XI','宼栋','其他',5),('XI','袁守诚','其他',5),
('XI','袁天罡','其他',5),('XI','敖摩昂','其他',5),('XI','敖闰','其他',5);

-- ============================================================
-- 5. 关系表 t_relation  (使用 SELECT JOIN 形式自动查找 source_id/target_id)
-- ============================================================

-- ===== 水浒传关系（核心） =====
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SHUI',s.id,s.name,t.id,t.name,'兄弟','兄弟' FROM `t_person` s,`t_person` t WHERE s.book_code='SHUI' AND s.name='宋江' AND s.diy_uuid IS NULL AND t.book_code='SHUI' AND t.name='武松' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SHUI',s.id,s.name,t.id,t.name,'兄弟','兄弟' FROM `t_person` s,`t_person` t WHERE s.book_code='SHUI' AND s.name='武松' AND s.diy_uuid IS NULL AND t.book_code='SHUI' AND t.name='宋江' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SHUI',s.id,s.name,t.id,t.name,'兄弟','兄弟' FROM `t_person` s,`t_person` t WHERE s.book_code='SHUI' AND s.name='李逵' AND s.diy_uuid IS NULL AND t.book_code='SHUI' AND t.name='宋江' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SHUI',s.id,s.name,t.id,t.name,'兄弟','兄弟' FROM `t_person` s,`t_person` t WHERE s.book_code='SHUI' AND s.name='宋江' AND s.diy_uuid IS NULL AND t.book_code='SHUI' AND t.name='李逵' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SHUI',s.id,s.name,t.id,t.name,'兄弟','兄弟' FROM `t_person` s,`t_person` t WHERE s.book_code='SHUI' AND s.name='宋清' AND s.diy_uuid IS NULL AND t.book_code='SHUI' AND t.name='宋江' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SHUI',s.id,s.name,t.id,t.name,'敌人','敌人' FROM `t_person` s,`t_person` t WHERE s.book_code='SHUI' AND s.name='高俅' AND s.diy_uuid IS NULL AND t.book_code='SHUI' AND t.name='宋江' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SHUI',s.id,s.name,t.id,t.name,'兄弟','兄弟' FROM `t_person` s,`t_person` t WHERE s.book_code='SHUI' AND s.name='宋江' AND s.diy_uuid IS NULL AND t.book_code='SHUI' AND t.name='晁盖' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SHUI',s.id,s.name,t.id,t.name,'兄弟','兄弟' FROM `t_person` s,`t_person` t WHERE s.book_code='SHUI' AND s.name='花荣' AND s.diy_uuid IS NULL AND t.book_code='SHUI' AND t.name='宋江' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SHUI',s.id,s.name,t.id,t.name,'姐夫','姐夫' FROM `t_person` s,`t_person` t WHERE s.book_code='SHUI' AND s.name='秦明' AND s.diy_uuid IS NULL AND t.book_code='SHUI' AND t.name='花荣' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SHUI',s.id,s.name,t.id,t.name,'妹夫','妹夫' FROM `t_person` s,`t_person` t WHERE s.book_code='SHUI' AND s.name='花荣' AND s.diy_uuid IS NULL AND t.book_code='SHUI' AND t.name='秦明' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SHUI',s.id,s.name,t.id,t.name,'兄弟','兄弟' FROM `t_person` s,`t_person` t WHERE s.book_code='SHUI' AND s.name='雷横' AND s.diy_uuid IS NULL AND t.book_code='SHUI' AND t.name='宋江' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SHUI',s.id,s.name,t.id,t.name,'兄弟','兄弟' FROM `t_person` s,`t_person` t WHERE s.book_code='SHUI' AND s.name='宋江' AND s.diy_uuid IS NULL AND t.book_code='SHUI' AND t.name='朱仝' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SHUI',s.id,s.name,t.id,t.name,'共事','共事' FROM `t_person` s,`t_person` t WHERE s.book_code='SHUI' AND s.name='朱仝' AND s.diy_uuid IS NULL AND t.book_code='SHUI' AND t.name='雷横' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SHUI',s.id,s.name,t.id,t.name,'师父','师父' FROM `t_person` s,`t_person` t WHERE s.book_code='SHUI' AND s.name='宋江' AND s.diy_uuid IS NULL AND t.book_code='SHUI' AND t.name='孔明' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SHUI',s.id,s.name,t.id,t.name,'徒弟','徒弟' FROM `t_person` s,`t_person` t WHERE s.book_code='SHUI' AND s.name='孔明' AND s.diy_uuid IS NULL AND t.book_code='SHUI' AND t.name='宋江' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SHUI',s.id,s.name,t.id,t.name,'敌人','敌人' FROM `t_person` s,`t_person` t WHERE s.book_code='SHUI' AND s.name='林冲' AND s.diy_uuid IS NULL AND t.book_code='SHUI' AND t.name='高俅' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SHUI',s.id,s.name,t.id,t.name,'敌人','敌人' FROM `t_person` s,`t_person` t WHERE s.book_code='SHUI' AND s.name='陆谦' AND s.diy_uuid IS NULL AND t.book_code='SHUI' AND t.name='林冲' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SHUI',s.id,s.name,t.id,t.name,'兄弟','兄弟' FROM `t_person` s,`t_person` t WHERE s.book_code='SHUI' AND s.name='林冲' AND s.diy_uuid IS NULL AND t.book_code='SHUI' AND t.name='鲁智深' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SHUI',s.id,s.name,t.id,t.name,'兄弟','兄弟' FROM `t_person` s,`t_person` t WHERE s.book_code='SHUI' AND s.name='鲁智深' AND s.diy_uuid IS NULL AND t.book_code='SHUI' AND t.name='史进' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SHUI',s.id,s.name,t.id,t.name,'师父','师父' FROM `t_person` s,`t_person` t WHERE s.book_code='SHUI' AND s.name='史进' AND s.diy_uuid IS NULL AND t.book_code='SHUI' AND t.name='王进' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SHUI',s.id,s.name,t.id,t.name,'兄弟','兄弟' FROM `t_person` s,`t_person` t WHERE s.book_code='SHUI' AND s.name='鲁智深' AND s.diy_uuid IS NULL AND t.book_code='SHUI' AND t.name='李忠' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SHUI',s.id,s.name,t.id,t.name,'兄弟','兄弟' FROM `t_person` s,`t_person` t WHERE s.book_code='SHUI' AND s.name='张横' AND s.diy_uuid IS NULL AND t.book_code='SHUI' AND t.name='张顺' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SHUI',s.id,s.name,t.id,t.name,'兄弟','兄弟' FROM `t_person` s,`t_person` t WHERE s.book_code='SHUI' AND s.name='阮小二' AND s.diy_uuid IS NULL AND t.book_code='SHUI' AND t.name='阮小五' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SHUI',s.id,s.name,t.id,t.name,'兄弟','兄弟' FROM `t_person` s,`t_person` t WHERE s.book_code='SHUI' AND s.name='阮小七' AND s.diy_uuid IS NULL AND t.book_code='SHUI' AND t.name='阮小二' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SHUI',s.id,s.name,t.id,t.name,'兄弟','兄弟' FROM `t_person` s,`t_person` t WHERE s.book_code='SHUI' AND s.name='吴用' AND s.diy_uuid IS NULL AND t.book_code='SHUI' AND t.name='晁盖' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SHUI',s.id,s.name,t.id,t.name,'兄弟','兄弟' FROM `t_person` s,`t_person` t WHERE s.book_code='SHUI' AND s.name='刘唐' AND s.diy_uuid IS NULL AND t.book_code='SHUI' AND t.name='晁盖' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SHUI',s.id,s.name,t.id,t.name,'妻','妻子' FROM `t_person` s,`t_person` t WHERE s.book_code='SHUI' AND s.name='孙二娘' AND s.diy_uuid IS NULL AND t.book_code='SHUI' AND t.name='张青' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SHUI',s.id,s.name,t.id,t.name,'夫','丈夫' FROM `t_person` s,`t_person` t WHERE s.book_code='SHUI' AND s.name='张青' AND s.diy_uuid IS NULL AND t.book_code='SHUI' AND t.name='孙二娘' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SHUI',s.id,s.name,t.id,t.name,'兄弟','兄弟' FROM `t_person` s,`t_person` t WHERE s.book_code='SHUI' AND s.name='卢俊义' AND s.diy_uuid IS NULL AND t.book_code='SHUI' AND t.name='燕青' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SHUI',s.id,s.name,t.id,t.name,'敌人','敌人' FROM `t_person` s,`t_person` t WHERE s.book_code='SHUI' AND s.name='卢俊义' AND s.diy_uuid IS NULL AND t.book_code='SHUI' AND t.name='史文恭' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SHUI',s.id,s.name,t.id,t.name,'兄弟','兄弟' FROM `t_person` s,`t_person` t WHERE s.book_code='SHUI' AND s.name='石秀' AND s.diy_uuid IS NULL AND t.book_code='SHUI' AND t.name='杨雄' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SHUI',s.id,s.name,t.id,t.name,'兄弟','兄弟' FROM `t_person` s,`t_person` t WHERE s.book_code='SHUI' AND s.name='关胜' AND s.diy_uuid IS NULL AND t.book_code='SHUI' AND t.name='呼延灼' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SHUI',s.id,s.name,t.id,t.name,'上级','上级' FROM `t_person` s,`t_person` t WHERE s.book_code='SHUI' AND s.name='蔡京' AND s.diy_uuid IS NULL AND t.book_code='SHUI' AND t.name='高俅' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SHUI',s.id,s.name,t.id,t.name,'父亲','父亲' FROM `t_person` s,`t_person` t WHERE s.book_code='SHUI' AND s.name='祝朝奉' AND s.diy_uuid IS NULL AND t.book_code='SHUI' AND t.name='祝龙' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SHUI',s.id,s.name,t.id,t.name,'兄弟','兄弟' FROM `t_person` s,`t_person` t WHERE s.book_code='SHUI' AND s.name='祝龙' AND s.diy_uuid IS NULL AND t.book_code='SHUI' AND t.name='祝彪' AND t.diy_uuid IS NULL;

-- ===== 红楼梦关系（核心） =====
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'HONG',s.id,s.name,t.id,t.name,'父亲','父亲' FROM `t_person` s,`t_person` t WHERE s.book_code='HONG' AND s.name='贾政' AND s.diy_uuid IS NULL AND t.book_code='HONG' AND t.name='贾宝玉' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'HONG',s.id,s.name,t.id,t.name,'母亲','母亲' FROM `t_person` s,`t_person` t WHERE s.book_code='HONG' AND s.name='王夫人' AND s.diy_uuid IS NULL AND t.book_code='HONG' AND t.name='贾宝玉' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'HONG',s.id,s.name,t.id,t.name,'妻','妻' FROM `t_person` s,`t_person` t WHERE s.book_code='HONG' AND s.name='薛宝钗' AND s.diy_uuid IS NULL AND t.book_code='HONG' AND t.name='贾宝玉' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'HONG',s.id,s.name,t.id,t.name,'夫','丈夫' FROM `t_person` s,`t_person` t WHERE s.book_code='HONG' AND s.name='贾宝玉' AND s.diy_uuid IS NULL AND t.book_code='HONG' AND t.name='薛宝钗' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'HONG',s.id,s.name,t.id,t.name,'表兄妹','表兄妹' FROM `t_person` s,`t_person` t WHERE s.book_code='HONG' AND s.name='贾宝玉' AND s.diy_uuid IS NULL AND t.book_code='HONG' AND t.name='林黛玉' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'HONG',s.id,s.name,t.id,t.name,'女儿','女儿' FROM `t_person` s,`t_person` t WHERE s.book_code='HONG' AND s.name='林黛玉' AND s.diy_uuid IS NULL AND t.book_code='HONG' AND t.name='林如海' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'HONG',s.id,s.name,t.id,t.name,'妻','妻' FROM `t_person` s,`t_person` t WHERE s.book_code='HONG' AND s.name='贾敏' AND s.diy_uuid IS NULL AND t.book_code='HONG' AND t.name='林如海' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'HONG',s.id,s.name,t.id,t.name,'外祖母','外祖母' FROM `t_person` s,`t_person` t WHERE s.book_code='HONG' AND s.name='贾母' AND s.diy_uuid IS NULL AND t.book_code='HONG' AND t.name='林黛玉' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'HONG',s.id,s.name,t.id,t.name,'妻','妻' FROM `t_person` s,`t_person` t WHERE s.book_code='HONG' AND s.name='王熙凤' AND s.diy_uuid IS NULL AND t.book_code='HONG' AND t.name='贾琏' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'HONG',s.id,s.name,t.id,t.name,'夫','丈夫' FROM `t_person` s,`t_person` t WHERE s.book_code='HONG' AND s.name='贾琏' AND s.diy_uuid IS NULL AND t.book_code='HONG' AND t.name='王熙凤' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'HONG',s.id,s.name,t.id,t.name,'父亲','父亲' FROM `t_person` s,`t_person` t WHERE s.book_code='HONG' AND s.name='贾赦' AND s.diy_uuid IS NULL AND t.book_code='HONG' AND t.name='贾琏' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'HONG',s.id,s.name,t.id,t.name,'兄弟','兄弟' FROM `t_person` s,`t_person` t WHERE s.book_code='HONG' AND s.name='贾政' AND s.diy_uuid IS NULL AND t.book_code='HONG' AND t.name='贾赦' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'HONG',s.id,s.name,t.id,t.name,'母亲','母亲' FROM `t_person` s,`t_person` t WHERE s.book_code='HONG' AND s.name='贾母' AND s.diy_uuid IS NULL AND t.book_code='HONG' AND t.name='贾政' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'HONG',s.id,s.name,t.id,t.name,'母亲','母亲' FROM `t_person` s,`t_person` t WHERE s.book_code='HONG' AND s.name='贾母' AND s.diy_uuid IS NULL AND t.book_code='HONG' AND t.name='贾赦' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'HONG',s.id,s.name,t.id,t.name,'妻','妻' FROM `t_person` s,`t_person` t WHERE s.book_code='HONG' AND s.name='王夫人' AND s.diy_uuid IS NULL AND t.book_code='HONG' AND t.name='贾政' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'HONG',s.id,s.name,t.id,t.name,'妾','妾' FROM `t_person` s,`t_person` t WHERE s.book_code='HONG' AND s.name='赵姨娘' AND s.diy_uuid IS NULL AND t.book_code='HONG' AND t.name='贾政' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'HONG',s.id,s.name,t.id,t.name,'儿子','儿子' FROM `t_person` s,`t_person` t WHERE s.book_code='HONG' AND s.name='贾环' AND s.diy_uuid IS NULL AND t.book_code='HONG' AND t.name='赵姨娘' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'HONG',s.id,s.name,t.id,t.name,'女儿','女儿' FROM `t_person` s,`t_person` t WHERE s.book_code='HONG' AND s.name='贾元春' AND s.diy_uuid IS NULL AND t.book_code='HONG' AND t.name='贾政' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'HONG',s.id,s.name,t.id,t.name,'母亲','母亲' FROM `t_person` s,`t_person` t WHERE s.book_code='HONG' AND s.name='薛姨妈' AND s.diy_uuid IS NULL AND t.book_code='HONG' AND t.name='薛蟠' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'HONG',s.id,s.name,t.id,t.name,'女儿','女儿' FROM `t_person` s,`t_person` t WHERE s.book_code='HONG' AND s.name='薛宝钗' AND s.diy_uuid IS NULL AND t.book_code='HONG' AND t.name='薛姨妈' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'HONG',s.id,s.name,t.id,t.name,'姐妹','姐妹' FROM `t_person` s,`t_person` t WHERE s.book_code='HONG' AND s.name='王夫人' AND s.diy_uuid IS NULL AND t.book_code='HONG' AND t.name='薛姨妈' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'HONG',s.id,s.name,t.id,t.name,'丫环','丫环' FROM `t_person` s,`t_person` t WHERE s.book_code='HONG' AND s.name='袭人' AND s.diy_uuid IS NULL AND t.book_code='HONG' AND t.name='贾宝玉' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'HONG',s.id,s.name,t.id,t.name,'丫环','丫环' FROM `t_person` s,`t_person` t WHERE s.book_code='HONG' AND s.name='晴雯' AND s.diy_uuid IS NULL AND t.book_code='HONG' AND t.name='贾宝玉' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'HONG',s.id,s.name,t.id,t.name,'妻','妻' FROM `t_person` s,`t_person` t WHERE s.book_code='HONG' AND s.name='秦可卿' AND s.diy_uuid IS NULL AND t.book_code='HONG' AND t.name='贾蓉' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'HONG',s.id,s.name,t.id,t.name,'父亲','父亲' FROM `t_person` s,`t_person` t WHERE s.book_code='HONG' AND s.name='贾珍' AND s.diy_uuid IS NULL AND t.book_code='HONG' AND t.name='贾蓉' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'HONG',s.id,s.name,t.id,t.name,'妻','妻' FROM `t_person` s,`t_person` t WHERE s.book_code='HONG' AND s.name='尤氏' AND s.diy_uuid IS NULL AND t.book_code='HONG' AND t.name='贾珍' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'HONG',s.id,s.name,t.id,t.name,'孙女','孙女' FROM `t_person` s,`t_person` t WHERE s.book_code='HONG' AND s.name='史湘云' AND s.diy_uuid IS NULL AND t.book_code='HONG' AND t.name='贾母' AND t.diy_uuid IS NULL;

-- ===== 三国演义关系（核心） =====
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SAN',s.id,s.name,t.id,t.name,'义兄弟','义弟' FROM `t_person` s,`t_person` t WHERE s.book_code='SAN' AND s.name='关羽' AND s.diy_uuid IS NULL AND t.book_code='SAN' AND t.name='刘备' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SAN',s.id,s.name,t.id,t.name,'义兄弟','义弟' FROM `t_person` s,`t_person` t WHERE s.book_code='SAN' AND s.name='张飞' AND s.diy_uuid IS NULL AND t.book_code='SAN' AND t.name='刘备' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SAN',s.id,s.name,t.id,t.name,'义兄弟','义兄' FROM `t_person` s,`t_person` t WHERE s.book_code='SAN' AND s.name='关羽' AND s.diy_uuid IS NULL AND t.book_code='SAN' AND t.name='张飞' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SAN',s.id,s.name,t.id,t.name,'儿子','儿子' FROM `t_person` s,`t_person` t WHERE s.book_code='SAN' AND s.name='关兴' AND s.diy_uuid IS NULL AND t.book_code='SAN' AND t.name='关羽' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SAN',s.id,s.name,t.id,t.name,'儿子','儿子' FROM `t_person` s,`t_person` t WHERE s.book_code='SAN' AND s.name='张苞' AND s.diy_uuid IS NULL AND t.book_code='SAN' AND t.name='张飞' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SAN',s.id,s.name,t.id,t.name,'主公','主公' FROM `t_person` s,`t_person` t WHERE s.book_code='SAN' AND s.name='刘备' AND s.diy_uuid IS NULL AND t.book_code='SAN' AND t.name='诸葛亮' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SAN',s.id,s.name,t.id,t.name,'妻','妻' FROM `t_person` s,`t_person` t WHERE s.book_code='SAN' AND s.name='黄月英' AND s.diy_uuid IS NULL AND t.book_code='SAN' AND t.name='诸葛亮' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SAN',s.id,s.name,t.id,t.name,'师父','师傅' FROM `t_person` s,`t_person` t WHERE s.book_code='SAN' AND s.name='诸葛亮' AND s.diy_uuid IS NULL AND t.book_code='SAN' AND t.name='姜维' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SAN',s.id,s.name,t.id,t.name,'徒弟','徒弟' FROM `t_person` s,`t_person` t WHERE s.book_code='SAN' AND s.name='姜维' AND s.diy_uuid IS NULL AND t.book_code='SAN' AND t.name='诸葛亮' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SAN',s.id,s.name,t.id,t.name,'兄弟','哥哥' FROM `t_person` s,`t_person` t WHERE s.book_code='SAN' AND s.name='诸葛瑾' AND s.diy_uuid IS NULL AND t.book_code='SAN' AND t.name='诸葛亮' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SAN',s.id,s.name,t.id,t.name,'儿子','儿子' FROM `t_person` s,`t_person` t WHERE s.book_code='SAN' AND s.name='诸葛瞻' AND s.diy_uuid IS NULL AND t.book_code='SAN' AND t.name='诸葛亮' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SAN',s.id,s.name,t.id,t.name,'妻','妻' FROM `t_person` s,`t_person` t WHERE s.book_code='SAN' AND s.name='甘氏' AND s.diy_uuid IS NULL AND t.book_code='SAN' AND t.name='刘备' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SAN',s.id,s.name,t.id,t.name,'儿子','儿子' FROM `t_person` s,`t_person` t WHERE s.book_code='SAN' AND s.name='刘禅' AND s.diy_uuid IS NULL AND t.book_code='SAN' AND t.name='甘氏' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SAN',s.id,s.name,t.id,t.name,'主公','主公' FROM `t_person` s,`t_person` t WHERE s.book_code='SAN' AND s.name='刘备' AND s.diy_uuid IS NULL AND t.book_code='SAN' AND t.name='赵云' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SAN',s.id,s.name,t.id,t.name,'主公','主公' FROM `t_person` s,`t_person` t WHERE s.book_code='SAN' AND s.name='刘备' AND s.diy_uuid IS NULL AND t.book_code='SAN' AND t.name='黄忠' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SAN',s.id,s.name,t.id,t.name,'主公','主公' FROM `t_person` s,`t_person` t WHERE s.book_code='SAN' AND s.name='刘备' AND s.diy_uuid IS NULL AND t.book_code='SAN' AND t.name='马超' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SAN',s.id,s.name,t.id,t.name,'主公','主公' FROM `t_person` s,`t_person` t WHERE s.book_code='SAN' AND s.name='刘备' AND s.diy_uuid IS NULL AND t.book_code='SAN' AND t.name='魏延' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SAN',s.id,s.name,t.id,t.name,'父亲','父亲' FROM `t_person` s,`t_person` t WHERE s.book_code='SAN' AND s.name='曹嵩' AND s.diy_uuid IS NULL AND t.book_code='SAN' AND t.name='曹操' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SAN',s.id,s.name,t.id,t.name,'儿子','儿子' FROM `t_person` s,`t_person` t WHERE s.book_code='SAN' AND s.name='曹丕' AND s.diy_uuid IS NULL AND t.book_code='SAN' AND t.name='卞氏' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SAN',s.id,s.name,t.id,t.name,'兄弟','弟弟' FROM `t_person` s,`t_person` t WHERE s.book_code='SAN' AND s.name='曹植' AND s.diy_uuid IS NULL AND t.book_code='SAN' AND t.name='曹丕' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SAN',s.id,s.name,t.id,t.name,'主公','主公' FROM `t_person` s,`t_person` t WHERE s.book_code='SAN' AND s.name='曹操' AND s.diy_uuid IS NULL AND t.book_code='SAN' AND t.name='荀彧' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SAN',s.id,s.name,t.id,t.name,'主公','主公' FROM `t_person` s,`t_person` t WHERE s.book_code='SAN' AND s.name='曹操' AND s.diy_uuid IS NULL AND t.book_code='SAN' AND t.name='郭嘉' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SAN',s.id,s.name,t.id,t.name,'主公','主公' FROM `t_person` s,`t_person` t WHERE s.book_code='SAN' AND s.name='曹操' AND s.diy_uuid IS NULL AND t.book_code='SAN' AND t.name='司马懿' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SAN',s.id,s.name,t.id,t.name,'儿子','儿子' FROM `t_person` s,`t_person` t WHERE s.book_code='SAN' AND s.name='司马师' AND s.diy_uuid IS NULL AND t.book_code='SAN' AND t.name='司马懿' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SAN',s.id,s.name,t.id,t.name,'儿子','儿子' FROM `t_person` s,`t_person` t WHERE s.book_code='SAN' AND s.name='司马昭' AND s.diy_uuid IS NULL AND t.book_code='SAN' AND t.name='司马懿' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SAN',s.id,s.name,t.id,t.name,'父亲','父亲' FROM `t_person` s,`t_person` t WHERE s.book_code='SAN' AND s.name='孙坚' AND s.diy_uuid IS NULL AND t.book_code='SAN' AND t.name='孙权' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SAN',s.id,s.name,t.id,t.name,'兄弟','弟弟' FROM `t_person` s,`t_person` t WHERE s.book_code='SAN' AND s.name='孙权' AND s.diy_uuid IS NULL AND t.book_code='SAN' AND t.name='孙策' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SAN',s.id,s.name,t.id,t.name,'母亲','母亲' FROM `t_person` s,`t_person` t WHERE s.book_code='SAN' AND s.name='吴国太' AND s.diy_uuid IS NULL AND t.book_code='SAN' AND t.name='孙权' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SAN',s.id,s.name,t.id,t.name,'夫','夫' FROM `t_person` s,`t_person` t WHERE s.book_code='SAN' AND s.name='周瑜' AND s.diy_uuid IS NULL AND t.book_code='SAN' AND t.name='小乔' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SAN',s.id,s.name,t.id,t.name,'妾','妾' FROM `t_person` s,`t_person` t WHERE s.book_code='SAN' AND s.name='大乔' AND s.diy_uuid IS NULL AND t.book_code='SAN' AND t.name='孙策' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SAN',s.id,s.name,t.id,t.name,'兄弟','妹妹' FROM `t_person` s,`t_person` t WHERE s.book_code='SAN' AND s.name='小乔' AND s.diy_uuid IS NULL AND t.book_code='SAN' AND t.name='大乔' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SAN',s.id,s.name,t.id,t.name,'主公','主公' FROM `t_person` s,`t_person` t WHERE s.book_code='SAN' AND s.name='孙权' AND s.diy_uuid IS NULL AND t.book_code='SAN' AND t.name='周瑜' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SAN',s.id,s.name,t.id,t.name,'妾','妾' FROM `t_person` s,`t_person` t WHERE s.book_code='SAN' AND s.name='孙尚香' AND s.diy_uuid IS NULL AND t.book_code='SAN' AND t.name='刘备' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SAN',s.id,s.name,t.id,t.name,'义父','义父' FROM `t_person` s,`t_person` t WHERE s.book_code='SAN' AND s.name='董卓' AND s.diy_uuid IS NULL AND t.book_code='SAN' AND t.name='吕布' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SAN',s.id,s.name,t.id,t.name,'妾','妾' FROM `t_person` s,`t_person` t WHERE s.book_code='SAN' AND s.name='貂蝉' AND s.diy_uuid IS NULL AND t.book_code='SAN' AND t.name='吕布' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'SAN',s.id,s.name,t.id,t.name,'兄弟','弟弟' FROM `t_person` s,`t_person` t WHERE s.book_code='SAN' AND s.name='袁术' AND s.diy_uuid IS NULL AND t.book_code='SAN' AND t.name='袁绍' AND t.diy_uuid IS NULL;

-- ===== 西游记关系（核心） =====
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'XI',s.id,s.name,t.id,t.name,'徒弟','徒弟' FROM `t_person` s,`t_person` t WHERE s.book_code='XI' AND s.name='孙悟空' AND s.diy_uuid IS NULL AND t.book_code='XI' AND t.name='唐僧' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'XI',s.id,s.name,t.id,t.name,'徒弟','徒弟' FROM `t_person` s,`t_person` t WHERE s.book_code='XI' AND s.name='猪八戒' AND s.diy_uuid IS NULL AND t.book_code='XI' AND t.name='唐僧' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'XI',s.id,s.name,t.id,t.name,'徒弟','徒弟' FROM `t_person` s,`t_person` t WHERE s.book_code='XI' AND s.name='沙僧' AND s.diy_uuid IS NULL AND t.book_code='XI' AND t.name='唐僧' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'XI',s.id,s.name,t.id,t.name,'徒弟','徒弟' FROM `t_person` s,`t_person` t WHERE s.book_code='XI' AND s.name='白龙马' AND s.diy_uuid IS NULL AND t.book_code='XI' AND t.name='唐僧' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'XI',s.id,s.name,t.id,t.name,'师父','师傅' FROM `t_person` s,`t_person` t WHERE s.book_code='XI' AND s.name='唐僧' AND s.diy_uuid IS NULL AND t.book_code='XI' AND t.name='孙悟空' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'XI',s.id,s.name,t.id,t.name,'师父','师傅' FROM `t_person` s,`t_person` t WHERE s.book_code='XI' AND s.name='菩提老祖' AND s.diy_uuid IS NULL AND t.book_code='XI' AND t.name='孙悟空' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'XI',s.id,s.name,t.id,t.name,'前世','前世' FROM `t_person` s,`t_person` t WHERE s.book_code='XI' AND s.name='金蝉子' AND s.diy_uuid IS NULL AND t.book_code='XI' AND t.name='唐僧' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'XI',s.id,s.name,t.id,t.name,'父亲','父亲' FROM `t_person` s,`t_person` t WHERE s.book_code='XI' AND s.name='陈光蕊' AND s.diy_uuid IS NULL AND t.book_code='XI' AND t.name='唐僧' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'XI',s.id,s.name,t.id,t.name,'母亲','母亲' FROM `t_person` s,`t_person` t WHERE s.book_code='XI' AND s.name='殷温娇' AND s.diy_uuid IS NULL AND t.book_code='XI' AND t.name='唐僧' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'XI',s.id,s.name,t.id,t.name,'义兄弟','义兄' FROM `t_person` s,`t_person` t WHERE s.book_code='XI' AND s.name='李世民' AND s.diy_uuid IS NULL AND t.book_code='XI' AND t.name='唐僧' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'XI',s.id,s.name,t.id,t.name,'前世','前世' FROM `t_person` s,`t_person` t WHERE s.book_code='XI' AND s.name='天蓬元帅' AND s.diy_uuid IS NULL AND t.book_code='XI' AND t.name='猪八戒' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'XI',s.id,s.name,t.id,t.name,'前世','前世' FROM `t_person` s,`t_person` t WHERE s.book_code='XI' AND s.name='卷帘大将' AND s.diy_uuid IS NULL AND t.book_code='XI' AND t.name='沙僧' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'XI',s.id,s.name,t.id,t.name,'父亲','父亲' FROM `t_person` s,`t_person` t WHERE s.book_code='XI' AND s.name='西海龙王' AND s.diy_uuid IS NULL AND t.book_code='XI' AND t.name='白龙马' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'XI',s.id,s.name,t.id,t.name,'义兄弟','义兄' FROM `t_person` s,`t_person` t WHERE s.book_code='XI' AND s.name='牛魔王' AND s.diy_uuid IS NULL AND t.book_code='XI' AND t.name='孙悟空' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'XI',s.id,s.name,t.id,t.name,'妻','妻' FROM `t_person` s,`t_person` t WHERE s.book_code='XI' AND s.name='铁扇公主' AND s.diy_uuid IS NULL AND t.book_code='XI' AND t.name='牛魔王' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'XI',s.id,s.name,t.id,t.name,'儿子','儿' FROM `t_person` s,`t_person` t WHERE s.book_code='XI' AND s.name='红孩儿' AND s.diy_uuid IS NULL AND t.book_code='XI' AND t.name='牛魔王' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'XI',s.id,s.name,t.id,t.name,'妾','妾' FROM `t_person` s,`t_person` t WHERE s.book_code='XI' AND s.name='玉面公主' AND s.diy_uuid IS NULL AND t.book_code='XI' AND t.name='牛魔王' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'XI',s.id,s.name,t.id,t.name,'徒弟','徒弟' FROM `t_person` s,`t_person` t WHERE s.book_code='XI' AND s.name='木吒' AND s.diy_uuid IS NULL AND t.book_code='XI' AND t.name='观音菩萨' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'XI',s.id,s.name,t.id,t.name,'徒弟','徒弟' FROM `t_person` s,`t_person` t WHERE s.book_code='XI' AND s.name='哪吒' AND s.diy_uuid IS NULL AND t.book_code='XI' AND t.name='如来' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'XI',s.id,s.name,t.id,t.name,'父','父' FROM `t_person` s,`t_person` t WHERE s.book_code='XI' AND s.name='李靖' AND s.diy_uuid IS NULL AND t.book_code='XI' AND t.name='哪吒' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'XI',s.id,s.name,t.id,t.name,'父','父' FROM `t_person` s,`t_person` t WHERE s.book_code='XI' AND s.name='李靖' AND s.diy_uuid IS NULL AND t.book_code='XI' AND t.name='木吒' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'XI',s.id,s.name,t.id,t.name,'仆人','仆人' FROM `t_person` s,`t_person` t WHERE s.book_code='XI' AND s.name='金角' AND s.diy_uuid IS NULL AND t.book_code='XI' AND t.name='太上老君' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'XI',s.id,s.name,t.id,t.name,'仆人','仆人' FROM `t_person` s,`t_person` t WHERE s.book_code='XI' AND s.name='银角' AND s.diy_uuid IS NULL AND t.book_code='XI' AND t.name='太上老君' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'XI',s.id,s.name,t.id,t.name,'坐骑','坐骑' FROM `t_person` s,`t_person` t WHERE s.book_code='XI' AND s.name='青狮' AND s.diy_uuid IS NULL AND t.book_code='XI' AND t.name='文殊菩萨' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'XI',s.id,s.name,t.id,t.name,'坐骑','坐骑' FROM `t_person` s,`t_person` t WHERE s.book_code='XI' AND s.name='白象' AND s.diy_uuid IS NULL AND t.book_code='XI' AND t.name='普贤菩萨' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'XI',s.id,s.name,t.id,t.name,'妻','妻' FROM `t_person` s,`t_person` t WHERE s.book_code='XI' AND s.name='嫦娥' AND s.diy_uuid IS NULL AND t.book_code='XI' AND t.name='后羿' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'XI',s.id,s.name,t.id,t.name,'父亲','父亲' FROM `t_person` s,`t_person` t WHERE s.book_code='XI' AND s.name='李渊' AND s.diy_uuid IS NULL AND t.book_code='XI' AND t.name='李世民' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'XI',s.id,s.name,t.id,t.name,'兄弟','兄' FROM `t_person` s,`t_person` t WHERE s.book_code='XI' AND s.name='李建成' AND s.diy_uuid IS NULL AND t.book_code='XI' AND t.name='李世民' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'XI',s.id,s.name,t.id,t.name,'师兄','师兄' FROM `t_person` s,`t_person` t WHERE s.book_code='XI' AND s.name='孙悟空' AND s.diy_uuid IS NULL AND t.book_code='XI' AND t.name='猪八戒' AND t.diy_uuid IS NULL;
INSERT IGNORE INTO `t_relation` (book_code,source_id,source_name,target_id,target_name,relation_type,relation_original) SELECT 'XI',s.id,s.name,t.id,t.name,'师弟','师弟' FROM `t_person` s,`t_person` t WHERE s.book_code='XI' AND s.name='沙僧' AND s.diy_uuid IS NULL AND t.book_code='XI' AND t.name='孙悟空' AND t.diy_uuid IS NULL;

-- ============================================================
-- 数据初始化完成。
-- 完整 750+ 条三元组数据可通过：
--   1. POST /api/diy/admin/import-classics 接口手动批量导入
--   2. 或发送 RabbitMQ 消息到 classicsage.kg.import.queue 异步导入
-- ============================================================
