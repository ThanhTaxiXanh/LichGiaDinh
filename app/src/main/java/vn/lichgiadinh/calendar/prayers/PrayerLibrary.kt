package vn.lichgiadinh.calendar.prayers

object PrayerLibrary {
    val prayers: List<Prayer> = listOf(
        Prayer(
            id = "gia-tien-mung-1-ram",
            title = "Văn khấn gia tiên mùng 1 và rằm",
            occasion = PrayerOccasion.GIA_TIEN_MUNG_1_RAM,
            summary = "Bài khấn gia tiên, Thổ công và các đấng Thần linh trong ngày mùng 1 hoặc ngày rằm âm lịch hằng tháng.",
            source = "Biên soạn rút gọn từ mẫu văn khấn gia tiên ngày mùng 1, rằm cổ truyền; nội dung do dự án tự biên tập.",
            offerings = listOf(
                "Hương",
                "Hoa tươi",
                "Trà",
                "Quả, bánh trái",
                "Nước",
                "Tiền vàng (tùy phong tục địa phương)"
            ),
            homage = listOf(
                "Con kính lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.",
                "Con kính lạy Hoàng thiên Hậu Thổ chư vị Tôn thần.",
                "Con kính lạy ngài Bản cảnh Thành hoàng, ngài Bản xứ Thổ địa, ngài Bản gia Táo quân cùng chư vị Tôn thần.",
                "Con kính lạy Tổ tiên, Hiển khảo, Hiển tỷ, chư vị Hương linh trong dòng họ."
            ),
            body = listOf(
                "Nhân ngày mùng 1 (hoặc ngày rằm) âm lịch, con sắm sửa hương hoa, trà quả, lễ vật, thắp hương dâng cúng Tổ tiên, chư vị Hương linh và các đấng Thần linh.",
                "Cúi xin chư vị Tôn thần, Tổ tiên, Hiển khảo, Hiển tỷ, chư vị Hương linh chứng giám lòng thành, phù hộ độ trì cho con cùng gia đình, thân bằng quyến thuộc được mạnh khỏe, bình an, tai qua nạn khỏi, trong nhà hòa thuận, mọi việc hanh thông.",
                "Con xin thành tâm kính cẩn dâng lễ."
            ),
            note = "Dùng cho ngày mùng 1 và ngày rằm hằng tháng; nếu trùng dịp lễ lớn có thể đọc thêm bài riêng của dịp đó."
        ),
        Prayer(
            id = "ngay-gio",
            title = "Văn khấn ngày giỗ",
            occasion = PrayerOccasion.NGAY_GIO,
            summary = "Bài khấn tưởng nhớ và dâng lễ trong ngày giỗ của Tổ tiên, người thân đã khuất.",
            source = "Biên soạn rút gọn từ mẫu văn khấn ngày giỗ cổ truyền; nội dung do dự án tự biên tập.",
            offerings = listOf(
                "Hương, hoa, trà, quả",
                "Mâm cơm cúng (chay hoặc mặn tùy gia đình)",
                "Nước, tiền vàng"
            ),
            homage = listOf(
                "Con kính lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.",
                "Con kính lạy Hoàng thiên Hậu Thổ chư vị Tôn thần.",
                "Con kính lạy ngài Bản cảnh Thành hoàng, ngài Bản xứ Thổ địa, ngài Bản gia Táo quân cùng chư vị Tôn thần.",
                "Con kính lạy Tổ tiên, Hiển khảo, Hiển tỷ, chư vị Hương linh trong dòng họ."
            ),
            body = listOf(
                "Nhân ngày giỗ của người thân trong dòng họ, con sắm sửa hương hoa, trà quả, mâm cơm cúng, lễ vật, thắp hương tưởng nhớ và kính dâng lên vong linh Tổ tiên, người đã khuất.",
                "Cúi xin Hương linh chứng giám lòng thành, về hưởng lễ vật, phù hộ cho con cháu trong gia đình được mạnh khỏe, bình an, đoàn kết, làm ăn thuận lợi, giữ gìn truyền thống hiếu thảo.",
                "Con xin thành tâm kính lễ."
            ),
            note = "Khi khấn, gia đình có thể nêu tên người được giỗ theo thói quen; nên chọn ngày giỗ đúng theo âm lịch của gia đình."
        ),
        Prayer(
            id = "ong-cong-ong-tao",
            title = "Văn khấn Ông Công Ông Táo",
            occasion = PrayerOccasion.ONG_CONG_ONG_TAO,
            summary = "Bài khấn tiễn đưa Ông Công, Ông Táo về chầu Trời ngày 23 tháng Chạp.",
            source = "Biên soạn rút gọn từ mẫu văn khấn Táo quân cổ truyền; nội dung do dự án tự biên tập.",
            offerings = listOf(
                "Hương, hoa, trà, quả, bánh kẹo",
                "Mâm cỗ (tùy điều kiện gia đình)",
                "Cá chép hoặc lễ vật tùy phong tục địa phương"
            ),
            homage = listOf(
                "Con kính lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.",
                "Con kính lạy Ngọc Hoàng Thượng đế cùng chư vị Thần linh.",
                "Con kính lạy ngài Đông Trù Tư mệnh Táo phủ Thần quân (Ông Công) và ngài Hỏa đức Táo quân (Ông Táo).",
                "Con kính lạy Tổ tiên, Hiển khảo, Hiển tỷ cùng chư vị Hương linh."
            ),
            body = listOf(
                "Nhân ngày 23 tháng Chạp âm lịch, con sắm sửa hương hoa, trà quả, mâm cỗ, lễ vật tiễn đưa Ông Công, Ông Táo về chầu Trời.",
                "Cúi xin hai ngài nhận lễ vật, lên chầu Trời tâu báo những điều tốt lành của gia đình, giảm bớt lỗi lầm, cầu xin phù hộ cho con cùng gia đình sang năm mới được bình an, mạnh khỏe, làm ăn thuận lợi, bếp lửa ấm no, trong nhà hòa thuận.",
                "Con xin thành tâm kính cẩn."
            ),
            note = "Tùy vùng miền, có nơi cúng ngày 23, có nơi cúng ngày 30 tháng Chạp; bài khấn dùng theo ngày người khấn chọn."
        ),
        Prayer(
            id = "giao-thua-ngoai-troi",
            title = "Văn khấn giao thừa ngoài trời",
            occasion = PrayerOccasion.GIAO_THUA,
            summary = "Bài khấn đêm giao thừa đặt lễ ngoài trời để nghênh đón năm mới.",
            source = "Biên soạn rút gọn từ mẫu văn khấn giao thừa ngoài trời cổ truyền; nội dung do dự án tự biên tập.",
            offerings = listOf(
                "Hương, hoa, trà, quả, bánh kẹo, tiền vàng",
                "Lễ ngoài trời có thể có gà trống luộc hoặc lễ vật tùy phong tục"
            ),
            homage = listOf(
                "Con kính lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.",
                "Con kính lạy chư vị Thiên thần hộ pháp, thiện thần và chư vị thần linh cai quản vùng đất này.",
                "Con kính lạy ngài Bản cảnh Thành hoàng, ngài Bản xứ Thổ địa cùng chư vị Tôn thần."
            ),
            body = listOf(
                "Giờ này là giờ giao thừa chuyển sang năm mới {{canChiYear}}, con sắm sửa hương hoa, trà quả, lễ vật, đặt lễ ngoài trời để nghênh đón năm mới.",
                "Cúi xin chư vị Tôn thần, các đấng Thần linh chứng giám lòng thành, phù hộ độ trì cho con cùng gia đình sang năm mới {{canChiYear}} được mạnh khỏe, bình an, hòa thuận, tránh mọi điều dữ, đón nhiều điều lành, mọi việc hanh thông.",
                "Con xin thành tâm kính lễ."
            ),
            note = "Thường cúng giao thừa ngoài trời trước, sau đó cúng giao thừa trong nhà theo phong tục từng vùng."
        ),
        Prayer(
            id = "mung-1-tet",
            title = "Văn khấn mùng 1 Tết",
            occasion = PrayerOccasion.MUNG_1_TET,
            summary = "Bài khấn Tổ tiên, Thần linh trong ngày mùng 1 Tết tại nhà.",
            source = "Biên soạn rút gọn từ mẫu văn khấn mùng 1 Tết cổ truyền; nội dung do dự án tự biên tập.",
            offerings = listOf(
                "Hương, hoa, trà, quả, bánh chưng hoặc bánh tét, mứt, rượu",
                "Mâm cỗ ngày Tết (tùy truyền thống gia đình)"
            ),
            homage = listOf(
                "Con kính lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.",
                "Con kính lạy Hoàng thiên Hậu Thổ chư vị Tôn thần.",
                "Con kính lạy ngài Bản cảnh Thành hoàng, ngài Bản xứ Thổ địa, ngài Bản gia Táo quân cùng chư vị Tôn thần.",
                "Con kính lạy Tổ tiên, Hiển khảo, Hiển tỷ, chư vị Hương linh trong dòng họ."
            ),
            body = listOf(
                "Nay là ngày mùng 1 Tết, con sắm sửa hương hoa, trà quả, bánh mứt, lễ vật dâng cúng Tổ tiên, chư vị Tôn thần.",
                "Kính chúc Tổ tiên, chư vị Tôn thần năm mới {{canChiYear}} an lành; cúi xin chứng giám lòng thành, phù hộ con cùng gia đình, dòng họ được bình an, thịnh vượng, sức khỏe dồi dào, may mắn cả năm.",
                "Con xin kính cẩn dâng lễ."
            ),
            note = "Dùng trong ngày mùng 1 Tết tại nhà; nhiều gia đình khấn Tổ tiên trước rồi mới đi chúc Tết họ hàng."
        ),
        Prayer(
            id = "ram-thang-gieng",
            title = "Văn khấn Rằm tháng Giêng",
            occasion = PrayerOccasion.RAM_THANG_GIENG,
            summary = "Bài khấn Tết Nguyên tiêu, cầu an đầu năm cho gia đình.",
            source = "Biên soạn rút gọn từ mẫu văn khấn Rằm tháng Giêng cổ truyền; nội dung do dự án tự biên tập.",
            offerings = listOf(
                "Hương, hoa, trà, quả",
                "Bánh trôi nước (tùy miền)",
                "Mâm cỗ chay hoặc mặn"
            ),
            homage = listOf(
                "Con kính lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.",
                "Con kính lạy Hoàng thiên Hậu Thổ chư vị Tôn thần.",
                "Con kính lạy ngài Bản cảnh Thành hoàng, ngài Bản xứ Thổ địa, ngài Bản gia Táo quân cùng chư vị Tôn thần.",
                "Con kính lạy Tổ tiên, Hiển khảo, Hiển tỷ, chư vị Hương linh trong dòng họ."
            ),
            body = listOf(
                "Nhân ngày Rằm tháng Giêng (Tết Nguyên tiêu), con sắm sửa hương hoa, trà quả, lễ vật dâng cúng chư Phật, Tổ tiên và chư vị Tôn thần.",
                "Cúi xin chư Phật từ bi gia hộ, Tổ tiên chứng giám lòng thành, phù hộ cho con cùng gia đình cả năm {{canChiYear}} được bình an, mạnh khỏe, hòa thuận, mọi việc hanh thông như ý.",
                "Con xin thành tâm kính lễ."
            ),
            note = "Rằm tháng Giêng là dịp cầu an đầu năm; lễ chay hoặc mặn tùy gia đình, giữ lòng thành kính là chính."
        ),
        Prayer(
            id = "ram-thang-bay",
            title = "Văn khấn Rằm tháng Bảy",
            occasion = PrayerOccasion.RAM_THANG_BAY,
            summary = "Bài khấn lễ Vu Lan báo hiếu, cầu siêu cho tiền nhân và cô hồn.",
            source = "Biên soạn rút gọn từ mẫu văn khấn Rằm tháng Bảy, lễ Vu Lan cổ truyền; nội dung do dự án tự biên tập.",
            offerings = listOf(
                "Hương, hoa, trà, quả",
                "Mâm cỗ chay",
                "Bánh, gạo, muối, đồ bố thí cô hồn (tùy phong tục)"
            ),
            homage = listOf(
                "Con kính lạy chư Phật mười phương, chư vị Bồ Tát, chư vị Hiền Thánh Tăng.",
                "Con kính lạy Hoàng thiên Hậu Thổ chư vị Tôn thần.",
                "Con kính lạy Tổ tiên, Hiển khảo, Hiển tỷ, chư vị Hương linh trong dòng họ.",
                "Con kính lạy chư vị Hương linh, cô hồn các đẳng."
            ),
            body = listOf(
                "Nhân ngày Rằm tháng Bảy, lễ Vu Lan báo hiếu, con sắm sửa hương hoa, trà quả, mâm cỗ cúng, lễ vật dâng cúng chư Phật, Tổ tiên và chuẩn bị đồ bố thí cho cô hồn.",
                "Cúi xin chư Phật, chư vị Tôn thần hộ niệm, Tổ tiên chứng giám; cầu cho cha mẹ, tiền nhân quá cố được siêu sinh tịnh độ, cầu siêu cho chư vị Hương linh, cô hồn thoát khỏi khổ nạn, và phù hộ con cùng gia đình được bình an, hiếu thuận, mạnh khỏe.",
                "Con xin thành tâm kính lễ và phát tâm bố thí."
            ),
            note = "Tùy vùng, lễ Vu Lan có thể cúng ngày 14 hoặc 15 âm lịch; bài khấn dùng theo ngày người khấn chọn."
        ),
        Prayer(
            id = "thanh-minh",
            title = "Văn khấn tiết Thanh minh",
            occasion = PrayerOccasion.THANH_MINH,
            summary = "Bài khấn tảo mộ, tưởng nhớ Tổ tiên trong tiết Thanh minh.",
            source = "Biên soạn rút gọn từ mẫu văn khấn Thanh minh cổ truyền; nội dung do dự án tự biên tập.",
            offerings = listOf(
                "Hương, hoa, trà, quả, tiền vàng",
                "Vật lễ tùy gia đình; dọn dẹp phần mộ trước khi thắp hương"
            ),
            homage = listOf(
                "Con kính lạy chín phương Trời, mười phương Chư Phật, Chư Phật mười phương.",
                "Con kính lạy Tổ tiên, Hiển khảo, Hiển tỷ, chư vị Hương linh trong dòng họ.",
                "Con kính lạy ngài Bản cảnh Thành hoàng, ngài Bản xứ Thổ địa cùng chư vị Tôn thần."
            ),
            body = listOf(
                "Trong tiết Thanh minh, con sắm sửa hương hoa, trà quả, lễ vật, đến nơi phần mộ Tổ tiên để dâng hương, tưởng nhớ và tảo mộ.",
                "Cúi xin Tổ tiên, chư vị Hương linh chứng giám lòng thành, nhận lễ vật, phù hộ độ trì cho con cháu trong dòng họ được mạnh khỏe, bình an, đoàn kết, giữ gìn nền nếp gia đình.",
                "Con xin kính cẩn dâng lễ."
            ),
            note = "Thanh minh diễn ra trong khoảng đầu đến giữa tháng 4 dương lịch theo tiết khí; có thể chọn ngày phù hợp trong tiết."
        )
    )

    fun byId(id: String): Prayer? = prayers.firstOrNull { it.id == id }
}
