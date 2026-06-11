import { onMounted, ref } from 'vue';
import { ElMessage } from 'element-plus';
import { reserveAppointmentApi } from '@/api/appointment';
import { getCounselorListApi, getCounselorSlotListApi } from '@/api/counselor';
import { useUserStore } from '@/stores/user';
const userStore = useUserStore();
const counselors = ref([]);
const currentSlots = ref([]);
const selectedCounselorId = ref(0);
const slotLoading = ref(false);
const reserveLoadingMap = ref({});
const selectCounselor = (id) => {
    selectedCounselorId.value = id;
    loadSlots(id);
};
const isSlotAvailable = (slot) => slot.reservedCount < slot.maxCount;
const loadCounselors = async () => {
    counselors.value = await getCounselorListApi();
    if (counselors.value.length > 0) {
        selectedCounselorId.value = counselors.value[0].id;
        await loadSlots(selectedCounselorId.value);
    }
};
const loadSlots = async (counselorId) => {
    slotLoading.value = true;
    try {
        currentSlots.value = await getCounselorSlotListApi(counselorId);
    }
    finally {
        slotLoading.value = false;
    }
};
const reserve = async (slotId) => {
    if (!userStore.userId) {
        ElMessage.error('未识别到当前用户，请重新登录');
        return;
    }
    reserveLoadingMap.value[slotId] = true;
    try {
        await reserveAppointmentApi(userStore.userId, slotId);
        ElMessage.success('预约成功');
        await loadSlots(selectedCounselorId.value);
    }
    finally {
        reserveLoadingMap.value[slotId] = false;
    }
};
onMounted(() => {
    loadCounselors();
});
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_ctx = {};
let __VLS_components;
let __VLS_directives;
/** @type {__VLS_StyleScopedClasses['c-card']} */ ;
/** @type {__VLS_StyleScopedClasses['c-head']} */ ;
/** @type {__VLS_StyleScopedClasses['c-head']} */ ;
// CSS variable injection 
// CSS variable injection end 
__VLS_asFunctionalElement(__VLS_intrinsicElements.div, __VLS_intrinsicElements.div)({
    ...{ class: "page-card" },
});
__VLS_asFunctionalElement(__VLS_intrinsicElements.h2, __VLS_intrinsicElements.h2)({});
const __VLS_0 = {}.ElAlert;
/** @type {[typeof __VLS_components.ElAlert, typeof __VLS_components.elAlert, typeof __VLS_components.ElAlert, typeof __VLS_components.elAlert, ]} */ ;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent(__VLS_0, new __VLS_0({
    type: "success",
    showIcon: true,
    closable: (false),
    ...{ style: {} },
}));
const __VLS_2 = __VLS_1({
    type: "success",
    showIcon: true,
    closable: (false),
    ...{ style: {} },
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
__VLS_3.slots.default;
var __VLS_3;
const __VLS_4 = {}.ElRow;
/** @type {[typeof __VLS_components.ElRow, typeof __VLS_components.elRow, typeof __VLS_components.ElRow, typeof __VLS_components.elRow, ]} */ ;
// @ts-ignore
const __VLS_5 = __VLS_asFunctionalComponent(__VLS_4, new __VLS_4({
    gutter: (16),
}));
const __VLS_6 = __VLS_5({
    gutter: (16),
}, ...__VLS_functionalComponentArgsRest(__VLS_5));
__VLS_7.slots.default;
for (const [item] of __VLS_getVForSourceType((__VLS_ctx.counselors))) {
    const __VLS_8 = {}.ElCol;
    /** @type {[typeof __VLS_components.ElCol, typeof __VLS_components.elCol, typeof __VLS_components.ElCol, typeof __VLS_components.elCol, ]} */ ;
    // @ts-ignore
    const __VLS_9 = __VLS_asFunctionalComponent(__VLS_8, new __VLS_8({
        key: (item.id),
        span: (12),
    }));
    const __VLS_10 = __VLS_9({
        key: (item.id),
        span: (12),
    }, ...__VLS_functionalComponentArgsRest(__VLS_9));
    __VLS_11.slots.default;
    const __VLS_12 = {}.ElCard;
    /** @type {[typeof __VLS_components.ElCard, typeof __VLS_components.elCard, typeof __VLS_components.ElCard, typeof __VLS_components.elCard, ]} */ ;
    // @ts-ignore
    const __VLS_13 = __VLS_asFunctionalComponent(__VLS_12, new __VLS_12({
        ...{ 'onClick': {} },
        ...{ class: "c-card" },
        ...{ class: ({ active: item.id === __VLS_ctx.selectedCounselorId }) },
        shadow: "hover",
    }));
    const __VLS_14 = __VLS_13({
        ...{ 'onClick': {} },
        ...{ class: "c-card" },
        ...{ class: ({ active: item.id === __VLS_ctx.selectedCounselorId }) },
        shadow: "hover",
    }, ...__VLS_functionalComponentArgsRest(__VLS_13));
    let __VLS_16;
    let __VLS_17;
    let __VLS_18;
    const __VLS_19 = {
        onClick: (...[$event]) => {
            __VLS_ctx.selectCounselor(item.id);
        }
    };
    __VLS_15.slots.default;
    __VLS_asFunctionalElement(__VLS_intrinsicElements.div, __VLS_intrinsicElements.div)({
        ...{ class: "c-head" },
    });
    const __VLS_20 = {}.ElAvatar;
    /** @type {[typeof __VLS_components.ElAvatar, typeof __VLS_components.elAvatar, ]} */ ;
    // @ts-ignore
    const __VLS_21 = __VLS_asFunctionalComponent(__VLS_20, new __VLS_20({
        src: (item.avatar),
        size: (56),
    }));
    const __VLS_22 = __VLS_21({
        src: (item.avatar),
        size: (56),
    }, ...__VLS_functionalComponentArgsRest(__VLS_21));
    __VLS_asFunctionalElement(__VLS_intrinsicElements.div, __VLS_intrinsicElements.div)({});
    __VLS_asFunctionalElement(__VLS_intrinsicElements.h3, __VLS_intrinsicElements.h3)({});
    (item.name);
    __VLS_asFunctionalElement(__VLS_intrinsicElements.p, __VLS_intrinsicElements.p)({});
    (item.title);
    __VLS_asFunctionalElement(__VLS_intrinsicElements.p, __VLS_intrinsicElements.p)({});
    (item.description);
    var __VLS_15;
    var __VLS_11;
}
var __VLS_7;
const __VLS_24 = {}.ElDivider;
/** @type {[typeof __VLS_components.ElDivider, typeof __VLS_components.elDivider, ]} */ ;
// @ts-ignore
const __VLS_25 = __VLS_asFunctionalComponent(__VLS_24, new __VLS_24({}));
const __VLS_26 = __VLS_25({}, ...__VLS_functionalComponentArgsRest(__VLS_25));
__VLS_asFunctionalElement(__VLS_intrinsicElements.h3, __VLS_intrinsicElements.h3)({});
const __VLS_28 = {}.ElTable;
/** @type {[typeof __VLS_components.ElTable, typeof __VLS_components.elTable, typeof __VLS_components.ElTable, typeof __VLS_components.elTable, ]} */ ;
// @ts-ignore
const __VLS_29 = __VLS_asFunctionalComponent(__VLS_28, new __VLS_28({
    data: (__VLS_ctx.currentSlots),
    border: true,
}));
const __VLS_30 = __VLS_29({
    data: (__VLS_ctx.currentSlots),
    border: true,
}, ...__VLS_functionalComponentArgsRest(__VLS_29));
__VLS_asFunctionalDirective(__VLS_directives.vLoading)(null, { ...__VLS_directiveBindingRestFields, value: (__VLS_ctx.slotLoading) }, null, null);
__VLS_31.slots.default;
const __VLS_32 = {}.ElTableColumn;
/** @type {[typeof __VLS_components.ElTableColumn, typeof __VLS_components.elTableColumn, ]} */ ;
// @ts-ignore
const __VLS_33 = __VLS_asFunctionalComponent(__VLS_32, new __VLS_32({
    prop: "slotDate",
    label: "日期",
    width: "120",
}));
const __VLS_34 = __VLS_33({
    prop: "slotDate",
    label: "日期",
    width: "120",
}, ...__VLS_functionalComponentArgsRest(__VLS_33));
const __VLS_36 = {}.ElTableColumn;
/** @type {[typeof __VLS_components.ElTableColumn, typeof __VLS_components.elTableColumn, typeof __VLS_components.ElTableColumn, typeof __VLS_components.elTableColumn, ]} */ ;
// @ts-ignore
const __VLS_37 = __VLS_asFunctionalComponent(__VLS_36, new __VLS_36({
    label: "时间段",
    width: "160",
}));
const __VLS_38 = __VLS_37({
    label: "时间段",
    width: "160",
}, ...__VLS_functionalComponentArgsRest(__VLS_37));
__VLS_39.slots.default;
{
    const { default: __VLS_thisSlot } = __VLS_39.slots;
    const [{ row }] = __VLS_getSlotParams(__VLS_thisSlot);
    (row.startTime);
    (row.endTime);
}
var __VLS_39;
const __VLS_40 = {}.ElTableColumn;
/** @type {[typeof __VLS_components.ElTableColumn, typeof __VLS_components.elTableColumn, typeof __VLS_components.ElTableColumn, typeof __VLS_components.elTableColumn, ]} */ ;
// @ts-ignore
const __VLS_41 = __VLS_asFunctionalComponent(__VLS_40, new __VLS_40({
    label: "剩余名额",
}));
const __VLS_42 = __VLS_41({
    label: "剩余名额",
}, ...__VLS_functionalComponentArgsRest(__VLS_41));
__VLS_43.slots.default;
{
    const { default: __VLS_thisSlot } = __VLS_43.slots;
    const [{ row }] = __VLS_getSlotParams(__VLS_thisSlot);
    const __VLS_44 = {}.ElTag;
    /** @type {[typeof __VLS_components.ElTag, typeof __VLS_components.elTag, typeof __VLS_components.ElTag, typeof __VLS_components.elTag, ]} */ ;
    // @ts-ignore
    const __VLS_45 = __VLS_asFunctionalComponent(__VLS_44, new __VLS_44({
        type: (__VLS_ctx.isSlotAvailable(row) ? 'success' : 'danger'),
    }));
    const __VLS_46 = __VLS_45({
        type: (__VLS_ctx.isSlotAvailable(row) ? 'success' : 'danger'),
    }, ...__VLS_functionalComponentArgsRest(__VLS_45));
    __VLS_47.slots.default;
    (row.maxCount - row.reservedCount);
    (row.maxCount);
    var __VLS_47;
}
var __VLS_43;
const __VLS_48 = {}.ElTableColumn;
/** @type {[typeof __VLS_components.ElTableColumn, typeof __VLS_components.elTableColumn, typeof __VLS_components.ElTableColumn, typeof __VLS_components.elTableColumn, ]} */ ;
// @ts-ignore
const __VLS_49 = __VLS_asFunctionalComponent(__VLS_48, new __VLS_48({
    label: "操作",
    width: "140",
}));
const __VLS_50 = __VLS_49({
    label: "操作",
    width: "140",
}, ...__VLS_functionalComponentArgsRest(__VLS_49));
__VLS_51.slots.default;
{
    const { default: __VLS_thisSlot } = __VLS_51.slots;
    const [{ row }] = __VLS_getSlotParams(__VLS_thisSlot);
    const __VLS_52 = {}.ElButton;
    /** @type {[typeof __VLS_components.ElButton, typeof __VLS_components.elButton, typeof __VLS_components.ElButton, typeof __VLS_components.elButton, ]} */ ;
    // @ts-ignore
    const __VLS_53 = __VLS_asFunctionalComponent(__VLS_52, new __VLS_52({
        ...{ 'onClick': {} },
        type: "primary",
        size: "small",
        loading: (__VLS_ctx.reserveLoadingMap[row.id]),
        disabled: (!__VLS_ctx.isSlotAvailable(row)),
    }));
    const __VLS_54 = __VLS_53({
        ...{ 'onClick': {} },
        type: "primary",
        size: "small",
        loading: (__VLS_ctx.reserveLoadingMap[row.id]),
        disabled: (!__VLS_ctx.isSlotAvailable(row)),
    }, ...__VLS_functionalComponentArgsRest(__VLS_53));
    let __VLS_56;
    let __VLS_57;
    let __VLS_58;
    const __VLS_59 = {
        onClick: (...[$event]) => {
            __VLS_ctx.reserve(row.id);
        }
    };
    __VLS_55.slots.default;
    var __VLS_55;
}
var __VLS_51;
var __VLS_31;
__VLS_asFunctionalElement(__VLS_intrinsicElements.p, __VLS_intrinsicElements.p)({
    ...{ class: "tip" },
});
/** @type {__VLS_StyleScopedClasses['page-card']} */ ;
/** @type {__VLS_StyleScopedClasses['c-card']} */ ;
/** @type {__VLS_StyleScopedClasses['c-head']} */ ;
/** @type {__VLS_StyleScopedClasses['tip']} */ ;
var __VLS_dollars;
const __VLS_self = (await import('vue')).defineComponent({
    setup() {
        return {
            counselors: counselors,
            currentSlots: currentSlots,
            selectedCounselorId: selectedCounselorId,
            slotLoading: slotLoading,
            reserveLoadingMap: reserveLoadingMap,
            selectCounselor: selectCounselor,
            isSlotAvailable: isSlotAvailable,
            reserve: reserve,
        };
    },
});
export default (await import('vue')).defineComponent({
    setup() {
        return {};
    },
});
; /* PartiallyEnd: #4569/main.vue */
//# sourceMappingURL=CounselorView.vue.js.map