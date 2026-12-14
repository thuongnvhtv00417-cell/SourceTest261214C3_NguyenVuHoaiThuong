#!/usr/bin/env python3
"""
Đọc báo cáo Surefire (target/surefire-reports/TEST-*.xml) sau khi chạy mvn test,
rồi điền cột Actual Result + Trạng thái vào testcase.md và tạo KET_QUA_CHAY_TEST.md.

Cách dùng (chạy từ thư mục gốc project, sau mỗi lần mvn test):
    python tools/cap_nhat_ket_qua.py
"""
import glob
import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
REPORT_DIR = ROOT / "target" / "surefire-reports"
TESTCASE = ROOT / "testcase.md"
OUT = ROOT / "KET_QUA_CHAY_TEST.md"

TC_RE = re.compile(r"TC_(JU|NG|SE)_(\d+b?)", re.IGNORECASE)
METHOD_RE = re.compile(r"tc(Ju|Ng|Se)(\d+)(b?)_", re.IGNORECASE)


def tc_id_from(name, classname, method_name):
    """Suy ra ID TC từ tên hiển thị hoặc tên method (vd. tcJu20b_... -> TC_JU_20b)."""
    for text in (name, method_name):
        if text:
            m = TC_RE.search(text)
            if m:
                return f"TC_{m.group(1).upper()}_{m.group(2)}"
            m = METHOD_RE.search(text)
            if m:
                return f"TC_{m.group(1).upper()}_{m.group(2)}{m.group(3)}"
    return None


def collect_results():
    results = {}
    files = glob.glob(str(REPORT_DIR / "TEST-*.xml"))
    if not files:
        sys.exit("Không tìm thấy báo cáo trong target/surefire-reports. Hãy chạy mvn test trước.")
    for f in files:
        root = ET.parse(f).getroot()
        for tc in root.iter("testcase"):
            name = tc.get("name", "")
            classname = tc.get("classname", "")
            method = tc.get("name", "")
            tc_id = tc_id_from(name, classname, method)
            if not tc_id:
                continue
            failure = tc.find("failure")
            if failure is None:
                failure = tc.find("error")
            skipped = tc.find("skipped")
            if skipped is not None:
                status, msg = "SKIPPED", "Bị bỏ qua"
            elif failure is not None:
                status = "FAIL"
                msg = (failure.get("message") or "").strip().replace("\n", " ")[:300]
            else:
                status, msg = "PASS", "Khớp expected"
            # Một TC có thể có nhiều dòng (parameterized): FAIL thắng PASS
            prev = results.get(tc_id)
            if prev and prev[0] == "FAIL":
                continue
            results[tc_id] = (status, msg)
    return results


def update_testcase_md(results):
    lines = TESTCASE.read_text(encoding="utf-8").splitlines()
    updated = 0
    for i, line in enumerate(lines):
        m = re.match(r"\|\s*(TC_(?:JU|NG|SE)_\d+b?)\s*\|", line)
        if not m or m.group(1) not in results:
            continue
        status, msg = results[m.group(1)]
        cells = line.split("|")
        # cells: ['', ..., actual, status, ''] -> 2 ô cuối là Actual và Trạng thái
        cells[-3] = f" {msg if status != 'PASS' else 'Khớp expected'} "
        cells[-2] = f" {status} "
        lines[i] = "|".join(cells)
        updated += 1
    TESTCASE.write_text("\n".join(lines) + "\n", encoding="utf-8")
    return updated


def write_summary(results):
    def count(prefix):
        items = {k: v for k, v in results.items() if k.startswith(prefix)}
        passed = sum(1 for s, _ in items.values() if s == "PASS")
        return len(items), passed

    ju, ju_p = count("TC_JU_")
    ng, ng_p = count("TC_NG_")
    se, se_p = count("TC_SE_")
    lines = [
        "# Kết quả chạy test (tự sinh từ Surefire)",
        "",
        "| Bộ test | Tổng TC | PASS | FAIL/khác |",
        "| :--- | :---: | :---: | :---: |",
        f"| JUnit 5 | {ju} | {ju_p} | {ju - ju_p} |",
        f"| TestNG | {ng} | {ng_p} | {ng - ng_p} |",
        f"| Selenium | {se} | {se_p} | {se - se_p} |",
        "",
        "## Chi tiết các TC không PASS",
        "",
        "| ID | Trạng thái | Thông báo |",
        "| :--- | :--- | :--- |",
    ]
    for tc_id in sorted(results):
        status, msg = results[tc_id]
        if status != "PASS":
            lines.append(f"| {tc_id} | {status} | {msg} |")
    lines += [
        "",
        "Báo cáo chi tiết: `target/surefire-reports/` (XML/HTML/TXT), ảnh chụp: `target/screenshots/`.",
    ]
    OUT.write_text("\n".join(lines) + "\n", encoding="utf-8")


if __name__ == "__main__":
    res = collect_results()
    n = update_testcase_md(res)
    write_summary(res)
    print(f"Đã đọc {len(res)} TC từ báo cáo, cập nhật {n} dòng trong testcase.md.")
    print(f"Tóm tắt: {OUT.name}")
