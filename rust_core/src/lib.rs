use jni::objects::JClass;
use jni::sys::{jint, jlong};
use jni::JNIEnv;
use std::panic::{catch_unwind, AssertUnwindSafe};

fn calendar_day_to_bit(day: i32) -> i32 {
    match day {
        2 => 0x01,
        3 => 0x02,
        4 => 0x04,
        5 => 0x08,
        6 => 0x10,
        7 => 0x20,
        1 => 0x40,
        _ => 0,
    }
}

fn distance_to_next_day(bits: i32, start_day: i32) -> i32 {
    let masked = bits & 0x7F;
    if masked == 0 {
        return -1;
    }
    let mut day = start_day;
    for count in 0..7 {
        if (masked & calendar_day_to_bit(day)) != 0 {
            return count;
        }
        day += 1;
        if day > 7 {
            day = 1;
        }
    }
    -1
}

fn distance_to_previous_day(bits: i32, start_day: i32) -> i32 {
    let masked = bits & 0x7F;
    if masked == 0 {
        return -1;
    }
    let mut day = start_day;
    for count in 1..=7 {
        day -= 1;
        if day < 1 {
            day = 7;
        }
        if (masked & calendar_day_to_bit(day)) != 0 {
            return count;
        }
    }
    -1
}

#[no_mangle]
pub extern "system" fn Java_com_android_deskclock_RustCore_stopwatchTotalTime(
    _env: JNIEnv,
    _class: JClass,
    accumulated: jlong,
    last_start: jlong,
    now: jlong,
) -> jlong {
    catch_unwind(AssertUnwindSafe(|| {
        let delta = now.saturating_sub(last_start).max(0);
        accumulated.saturating_add(delta)
    }))
    .unwrap_or(accumulated)
}

#[no_mangle]
pub extern "system" fn Java_com_android_deskclock_RustCore_stopwatchDelta(
    _env: JNIEnv,
    _class: JClass,
    last_time: jlong,
    current_time: jlong,
) -> jlong {
    catch_unwind(AssertUnwindSafe(|| current_time.saturating_sub(last_time))).unwrap_or(0)
}

#[no_mangle]
pub extern "system" fn Java_com_android_deskclock_RustCore_weekdaysDistanceNext(
    _env: JNIEnv,
    _class: JClass,
    bits: jint,
    calendar_day: jint,
) -> jint {
    catch_unwind(AssertUnwindSafe(|| distance_to_next_day(bits, calendar_day))).unwrap_or(-1)
}

#[no_mangle]
pub extern "system" fn Java_com_android_deskclock_RustCore_weekdaysDistancePrev(
    _env: JNIEnv,
    _class: JClass,
    bits: jint,
    calendar_day: jint,
) -> jint {
    catch_unwind(AssertUnwindSafe(|| distance_to_previous_day(bits, calendar_day))).unwrap_or(-1)
}

#[no_mangle]
pub extern "system" fn Java_com_android_deskclock_RustCore_weekdaysCount(
    _env: JNIEnv,
    _class: JClass,
    bits: jint,
) -> jint {
    catch_unwind(AssertUnwindSafe(|| (bits & 0x7F).count_ones() as i32)).unwrap_or(0)
}
