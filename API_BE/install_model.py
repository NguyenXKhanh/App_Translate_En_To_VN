import argostranslate.package

argostranslate.package.update_package_index()
packages = argostranslate.package.get_available_packages()

package = next(
    p for p in packages if p.from_code == "en" and p.to_code == "vi"
)

argostranslate.package.install_from_path(package.download())
print("✔ Đã cài model dịch EN → VI")
