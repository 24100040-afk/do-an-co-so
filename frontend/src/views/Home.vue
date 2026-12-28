<script setup>
import { ref, onMounted } from "vue";
import { useRouter } from "vue-router";
import PublicLayout from "@/layouts/PublicLayout.vue";
import { catalogApi } from "@/api/catalog";
import { formatCurrency } from "@/utils/formatters";

const router = useRouter();

const services = ref([]);
const loadingServices = ref(true);

const SERVICE_IMAGES = [
  "https://images.unsplash.com/photo-1576091160399-112ba8d25d1d?auto=format&fit=crop&w=800&q=80",
  "https://images.unsplash.com/photo-1584982751601-97dcc096659c?auto=format&fit=crop&w=800&q=80",
  "https://images.unsplash.com/photo-1579684453423-f84349ef60b0?auto=format&fit=crop&w=800&q=80",
  "https://images.unsplash.com/photo-1551076805-e1869033e561?auto=format&fit=crop&w=800&q=80",
];

const specialties = [
  {
    name: "Nội tổng quát",
    desc: "Khám sàng lọc, chẩn đoán và điều trị các bệnh lý nội khoa.",
    icon: "🩺",
  },
  {
    name: "Tim mạch",
    desc: "Tầm soát huyết áp, điện tâm đồ và siêu âm tim chuyên sâu.",
    icon: "❤️",
  },
  {
    name: "Nhi khoa",
    desc: "Chăm sóc sức khỏe toàn diện cho trẻ sơ sinh và trẻ nhỏ.",
    icon: "👶",
  },
  {
    name: "Sản phụ khoa",
    desc: "Theo dõi thai kỳ, siêu âm 4D và tư vấn sức khỏe sinh sản.",
    icon: "🤱",
  },
  {
    name: "Chẩn đoán hình ảnh",
    desc: "Siêu âm, X-quang kỹ thuật số và chụp cộng hưởng từ hiện đại.",
    icon: "🩻",
  },
  {
    name: "Xét nghiệm",
    desc: "Hệ thống xét nghiệm sinh hóa, huyết học tự động, chính xác.",
    icon: "🧪",
  },
];

const highlights = [
  { number: "50+", label: "Bác sĩ chuyên khoa đầu ngành" },
  { number: "20.000+", label: "Lượt khám mỗi năm" },
  { number: "98%", label: "Bệnh nhân hài lòng dịch vụ" },
  { number: "24/7", label: "Hỗ trợ tư vấn & cấp cứu" },
];

const formatPrice = (price) => {
  if (!price && price !== 0) return "Liên hệ";
  return formatCurrency(price);
};

const getServiceImage = (index) => {
  return SERVICE_IMAGES[index % SERVICE_IMAGES.length];
};

const fetchFeaturedServices = async () => {
  try {
    loadingServices.value = true;
    const response = await catalogApi.services.list({ status: "ACTIVE" });
    const data = Array.isArray(response?.content)
      ? response.content
      : Array.isArray(response)
        ? response
        : [];
    services.value = data.slice(0, 4);
  } catch (err) {
    console.error("Lỗi tải dịch vụ nổi bật:", err);
    services.value = [];
  } finally {
    loadingServices.value = false;
  }
};

const goToBooking = (serviceId = null) => {
  if (serviceId) {
    router.push({ path: "/patient/booking", query: { serviceId } });
  } else {
    router.push("/patient/booking");
  }
};

onMounted(() => {
  fetchFeaturedServices();
});
</script>

<template>
  <PublicLayout>
    <div class="bg-[#f4f8f7] min-h-screen text-slate-800">
      <!-- Hero Banner -->
      <section
        class="relative bg-gradient-to-br from-[#0b3d35] via-[#0f5c4e] to-[#137a67] text-white overflow-hidden"
      >
        <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-14 lg:py-20">
          <div class="grid grid-cols-1 lg:grid-cols-12 gap-10 items-center">
            <div class="lg:col-span-7 space-y-6">
              <div
                class="inline-flex items-center gap-2 bg-white/10 backdrop-blur-sm border border-white/20 rounded-full px-4 py-1.5 text-sm font-medium"
              >
                <span
                  class="w-2 h-2 rounded-full bg-emerald-300 animate-pulse"
                ></span>
                Hệ thống đặt lịch khám trực tuyến MedBook
              </div>
              <h1
                class="text-3xl sm:text-4xl lg:text-5xl font-bold leading-tight tracking-tight"
              >
                Chăm sóc sức khỏe chuẩn quốc tế,
                <span class="text-emerald-200">tận tâm & hiện đại</span>
              </h1>
              <p
                class="text-base sm:text-lg text-emerald-50/90 max-w-2xl leading-relaxed"
              >
                Đặt lịch khám nhanh chóng với đội ngũ bác sĩ giàu kinh nghiệm,
                tra cứu kết quả khám và theo dõi đơn thuốc dễ dàng trên cùng một
                nền tảng.
              </p>
              <div class="flex flex-wrap gap-3 pt-2">
                <button
                  @click="goToBooking()"
                  class="px-6 py-3 rounded-xl bg-white text-[#0b3d35] font-semibold shadow-lg hover:bg-emerald-50 transition cursor-pointer"
                >
                  Đặt lịch khám ngay →
                </button>
                <router-link
                  to="/services"
                  class="px-6 py-3 rounded-xl bg-white/10 border border-white/30 text-white font-semibold hover:bg-white/20 transition"
                >
                  Xem danh sách dịch vụ
                </router-link>
              </div>
            </div>

            <div class="lg:col-span-5">
              <div
                class="relative rounded-2xl overflow-hidden shadow-2xl border-4 border-white/15"
              >
                <img
                  src="https://images.unsplash.com/photo-1551076805-e1869033e561?auto=format&fit=crop&w=1000&q=80"
                  alt="Đội ngũ bác sĩ MedBook"
                  class="w-full h-72 sm:h-80 lg:h-96 object-cover"
                />
                <div
                  class="absolute inset-0 bg-gradient-to-t from-[#0b3d35]/70 via-transparent to-transparent"
                ></div>
                <div
                  class="absolute bottom-4 left-4 right-4 bg-white/95 backdrop-blur-md text-slate-800 rounded-xl p-3.5 shadow-md flex items-center justify-between"
                >
                  <div>
                    <p class="text-xs text-slate-500 font-medium">
                      Hotline tư vấn & đặt lịch
                    </p>
                    <p class="text-base font-bold text-[#0b3d35]">
                      024 7300 8866
                    </p>
                  </div>
                  <div class="text-right">
                    <p class="text-xs text-slate-500 font-medium">
                      Cấp cứu 24/7
                    </p>
                    <p class="text-base font-bold text-rose-600">1900 1234</p>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- Quick Action Bar -->
      <section
        class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 -mt-8 relative z-10"
      >
        <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
          <button
            @click="goToBooking()"
            class="bg-white rounded-2xl p-5 shadow-md hover:shadow-lg border border-slate-100 flex items-center gap-4 text-left transition cursor-pointer group"
          >
            <div
              class="w-12 h-12 rounded-xl bg-emerald-50 text-[#0f5c4e] flex items-center justify-center text-2xl group-hover:bg-[#0f5c4e] group-hover:text-white transition"
            >
              📅
            </div>
            <div>
              <h3 class="font-bold text-slate-800">Đặt lịch khám</h3>
              <p class="text-sm text-slate-500">
                Chọn bác sĩ & khung giờ phù hợp
              </p>
            </div>
          </button>

          <router-link
            to="/doctors"
            class="bg-white rounded-2xl p-5 shadow-md hover:shadow-lg border border-slate-100 flex items-center gap-4 text-left transition group"
          >
            <div
              class="w-12 h-12 rounded-xl bg-emerald-50 text-[#0f5c4e] flex items-center justify-center text-2xl group-hover:bg-[#0f5c4e] group-hover:text-white transition"
            >
              👨‍⚕️
            </div>
            <div>
              <h3 class="font-bold text-slate-800">Tìm bác sĩ</h3>
              <p class="text-sm text-slate-500">
                Đội ngũ chuyên gia giàu kinh nghiệm
              </p>
            </div>
          </router-link>

          <router-link
            to="/services"
            class="bg-white rounded-2xl p-5 shadow-md hover:shadow-lg border border-slate-100 flex items-center gap-4 text-left transition group"
          >
            <div
              class="w-12 h-12 rounded-xl bg-emerald-50 text-[#0f5c4e] flex items-center justify-center text-2xl group-hover:bg-[#0f5c4e] group-hover:text-white transition"
            >
              🏥
            </div>
            <div>
              <h3 class="font-bold text-slate-800">Gói khám & Dịch vụ</h3>
              <p class="text-sm text-slate-500">
                Chi phí minh bạch, quy trình nhanh gọn
              </p>
            </div>
          </router-link>
        </div>
      </section>

      <!-- Featured Services (Live API) -->
      <section class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-16">
        <div
          class="flex flex-col sm:flex-row sm:items-end justify-between mb-8 gap-4"
        >
          <div>
            <p
              class="text-sm font-semibold text-[#0f5c4e] uppercase tracking-wider mb-1"
            >
              Dịch vụ nổi bật
            </p>
            <h2 class="text-2xl sm:text-3xl font-bold text-[#0b3d35]">
              Hệ thống dịch vụ y tế chất lượng cao
            </h2>
          </div>
          <router-link
            to="/services"
            class="inline-flex items-center gap-1.5 text-sm font-semibold text-[#0f5c4e] hover:text-[#0b3d35] transition"
          >
            Xem tất cả dịch vụ →
          </router-link>
        </div>

        <div
          v-if="loadingServices"
          class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6"
        >
          <div
            v-for="n in 4"
            :key="n"
            class="bg-white rounded-2xl p-4 shadow-sm border border-slate-100 animate-pulse"
          >
            <div class="h-44 bg-slate-200 rounded-xl mb-4"></div>
            <div class="h-5 bg-slate-200 rounded w-3/4 mb-2"></div>
            <div class="h-4 bg-slate-200 rounded w-full mb-4"></div>
            <div class="h-8 bg-slate-200 rounded w-1/2"></div>
          </div>
        </div>

        <div
          v-else-if="services.length"
          class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6"
        >
          <div
            v-for="(service, idx) in services"
            :key="service.id"
            class="bg-white rounded-2xl overflow-hidden shadow-sm hover:shadow-xl border border-slate-100 flex flex-col transition duration-300 group"
          >
            <div class="relative h-44 overflow-hidden bg-slate-100">
              <img
                :src="getServiceImage(idx)"
                :alt="service.name"
                class="w-full h-full object-cover group-hover:scale-105 transition duration-500"
              />
              <span
                v-if="service.durationMinutes"
                class="absolute top-3 right-3 bg-white/95 backdrop-blur-sm text-slate-700 text-xs font-semibold px-2.5 py-1 rounded-full shadow-sm"
              >
                ⏱ {{ service.durationMinutes }} phút
              </span>
            </div>

            <div class="p-5 flex-1 flex flex-col">
              <h3
                class="font-bold text-slate-900 text-base mb-1.5 line-clamp-1"
              >
                {{ service.name }}
              </h3>
              <p class="text-sm text-slate-500 mb-4 line-clamp-2 flex-1">
                {{
                  service.description ||
                  "Dịch vụ thăm khám và tư vấn chuyên sâu tại MedBook."
                }}
              </p>
              <div
                class="pt-3 border-t border-slate-100 flex items-center justify-between gap-2"
              >
                <div>
                  <p
                    class="text-[11px] uppercase tracking-wider text-slate-400 font-semibold"
                  >
                    Chi phí
                  </p>
                  <p class="text-base font-bold text-[#0b3d35]">
                    {{ formatPrice(service.price) }}
                  </p>
                </div>
                <button
                  @click="goToBooking(service.id)"
                  class="px-3.5 py-2 rounded-lg bg-[#0f5c4e] hover:bg-[#0b3d35] text-white text-xs font-semibold transition cursor-pointer"
                >
                  Đặt lịch →
                </button>
              </div>
            </div>
          </div>
        </div>

        <div
          v-else
          class="bg-white rounded-2xl p-10 text-center border border-slate-100 text-slate-500"
        >
          Hiện chưa có dịch vụ nào để hiển thị.
        </div>
      </section>

      <!-- Specialties Section -->
      <section class="bg-white py-16 border-y border-slate-100">
        <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div class="text-center max-w-2xl mx-auto mb-10">
            <p
              class="text-sm font-semibold text-[#0f5c4e] uppercase tracking-wider mb-1"
            >
              Chuyên khoa
            </p>
            <h2 class="text-2xl sm:text-3xl font-bold text-[#0b3d35]">
              Đa dạng chuyên khoa mũi nhọn
            </h2>
            <p class="text-sm sm:text-base text-slate-500 mt-2">
              Trang thiết bị hiện đại kết hợp quy trình thăm khám khép kín giúp
              tiết kiệm thời gian và nâng cao hiệu quả điều trị.
            </p>
          </div>

          <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-5">
            <div
              v-for="item in specialties"
              :key="item.name"
              class="rounded-2xl border border-slate-100 bg-[#f8fbfa] p-6 hover:border-[#0f5c4e]/30 hover:bg-white hover:shadow-md transition"
            >
              <div
                class="w-12 h-12 rounded-xl bg-emerald-100/70 flex items-center justify-center text-2xl mb-4"
              >
                {{ item.icon }}
              </div>
              <h3 class="font-bold text-slate-900 text-lg mb-1.5">
                {{ item.name }}
              </h3>
              <p class="text-sm text-slate-600 leading-relaxed">
                {{ item.desc }}
              </p>
            </div>
          </div>
        </div>
      </section>

      <!-- Stats / Trust Section -->
      <section class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-16">
        <div
          class="bg-gradient-to-r from-[#0b3d35] to-[#0f5c4e] rounded-3xl p-8 sm:p-12 text-white shadow-xl"
        >
          <div class="grid grid-cols-2 lg:grid-cols-4 gap-8 text-center">
            <div v-for="stat in highlights" :key="stat.label">
              <p
                class="text-3xl sm:text-4xl font-extrabold text-emerald-200 mb-1"
              >
                {{ stat.number }}
              </p>
              <p class="text-sm text-emerald-50/90 font-medium">
                {{ stat.label }}
              </p>
            </div>
          </div>
        </div>
      </section>
    </div>
  </PublicLayout>
</template>
