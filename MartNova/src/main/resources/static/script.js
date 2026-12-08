const API = "/api";
let products = [];
let bill = [];
let toastTimer;

const $ = (id) => document.getElementById(id);
const money = (value) => "₹" + Number(value || 0).toFixed(2);
const escapeHtml = (value) => String(value ?? "").replace(/[&<>"']/g, ch => ({
  "&":"&amp;", "<":"&lt;", ">":"&gt;", '"':"&quot;", "'":"&#39;"
}[ch]));

async function api(url, options = {}) {
  const response = await fetch(API + url, {
    headers: { "Content-Type": "application/json", ...(options.headers || {}) },
    ...options
  });
  // Session expired or not logged in: go to the login page
  if (response.status === 401) {
    window.location.href = "/login.html";
    throw new Error("Please log in again.");
  }
  if (response.status === 204) return null;
  const data = await response.json().catch(() => ({}));
  if (!response.ok) throw new Error(data.error || `Request failed (${response.status})`);
  return data;
}

function notify(message, isError = false) {
  const toast = $("toast");
  toast.textContent = message;
  toast.className = "toast show" + (isError ? " error" : "");
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => toast.className = "toast", 2800);
}

function showPage(name) {
  document.querySelectorAll(".page").forEach(page => page.classList.add("hidden"));
  $(name + "Page").classList.remove("hidden");
  document.querySelectorAll(".nav-link").forEach(button =>
    button.classList.toggle("active", button.dataset.page === name));
  const titles = {dashboard:"Dashboard", products:"Products", inventory:"Inventory", billing:"New sale", sales:"Sales history"};
  $("pageTitle").textContent = titles[name];
  if (name === "dashboard") loadDashboard();
  if (name === "products") loadProducts();
  if (name === "inventory") loadInventory();
  if (name === "billing") loadProducts().then(fillBillProductSelect);
  if (name === "sales") loadSales();
}

async function loadDashboard() {
  try {
    const data = await api("/dashboard");
    $("dashProducts").textContent = data.totalProducts;
    $("dashSales").textContent = money(data.todaySales);
    $("dashLow").textContent = data.lowStockItems;
    const low = await api("/products/low-stock");
    $("dashboardLowStock").innerHTML = low.length
      ? low.slice(0, 5).map(p => `<div class="bill-row"><span>${escapeHtml(p.name)}</span><b>${p.quantity} left</b></div>`).join("")
      : "No low-stock products. Your inventory looks good.";
  } catch (error) { notify(error.message, true); }
}

let productRequestId = 0;
async function loadProducts(searchTerm = "") {
  const requestId = ++productRequestId;
  try {
    const result = await api(searchTerm ? "/products/search?name=" + encodeURIComponent(searchTerm) : "/products");
    // Ignore out-of-date responses when the user types quickly in the search box
    if (requestId !== productRequestId) return products;
    products = result;
    renderProducts();
    fillBillProductSelect();
    return products;
  } catch (error) { notify(error.message, true); return []; }
}

function renderProducts() {
  $("productCount").textContent = `${products.length} product(s)`;
  $("productsTable").innerHTML = products.length ? products.map(p => `
    <tr>
      <td><span class="product-name">${escapeHtml(p.name)}</span><span class="product-sub">ID: ${p.id}</span></td>
      <td>${escapeHtml(p.category)}</td>
      <td>${money(p.price)}</td>
      <td>${p.quantity}</td>
      <td>${p.minStock}</td>
      <td><div class="row-actions"><button class="small-btn" data-edit="${p.id}">Edit</button><button class="small-btn danger" data-delete="${p.id}">Delete</button></div></td>
    </tr>`).join("") : `<tr><td colspan="6" class="empty-state">No products found. Add your first product.</td></tr>`;
}

async function loadInventory() {
  try {
    const list = await api("/products");
    $("inventoryTable").innerHTML = list.length ? list.map(p => {
      const low = p.quantity <= p.minStock;
      return `<tr><td><b>${escapeHtml(p.name)}</b></td><td>${escapeHtml(p.category)}</td><td>${p.quantity}</td><td>${p.minStock}</td><td><span class="status ${low ? "low" : "ok"}">${low ? "Restock needed" : "In stock"}</span></td></tr>`;
    }).join("") : `<tr><td colspan="5" class="empty-state">No products available.</td></tr>`;
  } catch (error) { notify(error.message, true); }
}

function openProductModal(product = null) {
  $("productForm").reset();
  $("productId").value = product?.id || "";
  $("modalTitle").textContent = product ? "Edit product" : "Add product";
  $("productName").value = product?.name || "";
  $("productCategory").value = product?.category || "";
  $("productPrice").value = product?.price ?? "";
  $("productQuantity").value = product?.quantity ?? "";
  $("productMinStock").value = product?.minStock ?? 10;
  $("productModal").classList.remove("hidden");
}
function closeProductModal() { $("productModal").classList.add("hidden"); }

async function saveProduct(event) {
  event.preventDefault();
  const id = $("productId").value;
  const product = {
    name: $("productName").value.trim(),
    category: $("productCategory").value.trim(),
    price: Number($("productPrice").value),
    quantity: Number($("productQuantity").value),
    minStock: Number($("productMinStock").value)
  };
  try {
    await api(id ? `/products/${id}` : "/products", {
      method: id ? "PUT" : "POST", body: JSON.stringify(product)
    });
    closeProductModal();
    notify(id ? "Product updated." : "Product added.");
    await loadProducts($("productSearch").value.trim());
    await loadDashboard();
  } catch (error) { notify(error.message, true); }
}

async function deleteProduct(id) {
  if (!confirm("Delete this product? This action cannot be undone.")) return;
  try {
    await api(`/products/${id}`, {method:"DELETE"});
    notify("Product deleted.");
    await loadProducts($("productSearch").value.trim());
    await loadDashboard();
  } catch (error) { notify(error.message, true); }
}

function fillBillProductSelect() {
  const select = $("billProduct");
  if (!select) return;
  const current = select.value;
  select.innerHTML = `<option value="">Choose a product</option>` + products
    .filter(p => p.quantity > 0)
    .map(p => `<option value="${p.id}">${escapeHtml(p.name)} — ${money(p.price)} (${p.quantity} available)</option>`).join("");
  if (current) select.value = current;
}

function renderBill() {
  $("billItems").innerHTML = bill.length ? bill.map((item, index) => `
    <div class="bill-row"><span>${escapeHtml(item.name)} × ${item.quantity}</span><span>${money(item.price * item.quantity)} <button data-remove-bill="${index}">Remove</button></span></div>`).join("")
    : `<div class="empty-state">No items added yet.</div>`;
  $("billTotal").textContent = money(bill.reduce((sum, item) => sum + item.price * item.quantity, 0));
}

function addBillItem() {
  const id = Number($("billProduct").value);
  const quantity = Number($("billQuantity").value);
  const product = products.find(p => p.id === id);
  if (!product) return notify("Choose a product first.", true);
  if (!Number.isInteger(quantity) || quantity < 1) return notify("Enter a valid quantity.", true);
  const existing = bill.find(item => item.productId === id);
  const alreadyAdded = existing ? existing.quantity : 0;
  if (alreadyAdded + quantity > product.quantity) return notify("Quantity exceeds available stock.", true);
  if (existing) existing.quantity += quantity;
  else bill.push({productId:id, name:product.name, price:Number(product.price), quantity});
  renderBill();
}

// Final bill: shows the customer name and lets the shopkeeper print it
function showReceipt(sale, items, customerName) {
  const total = items.reduce((sum, item) => sum + item.price * item.quantity, 0);
  $("receiptId").textContent = "#" + sale.id;
  $("receiptDate").textContent = new Date(sale.createdAt || Date.now()).toLocaleString("en-IN");
  $("receiptCustomer").textContent = customerName;
  $("receiptItems").innerHTML = items.map(item => `
    <tr><td>${escapeHtml(item.name)}</td><td>${item.quantity}</td><td>${money(item.price)}</td><td>${money(item.price * item.quantity)}</td></tr>`).join("");
  $("receiptTotal").textContent = money(total);
  $("receiptModal").classList.remove("hidden");
}
function closeReceipt() { $("receiptModal").classList.add("hidden"); }

// "Generate bill" flow starts here
async function completeSale() {
  if (!bill.length) return notify("Add at least one product to the bill.", true);
  const button = $("completeSale");
  if (button.disabled) return;           // prevent duplicate sales from double clicks
  button.disabled = true;
  try {
    const customerName = $("customerName").value.trim() || "Walk-in Customer";
    const billSnapshot = bill.map(item => ({...item}));
    const result = await api("/sales", {
      method:"POST",
      body:JSON.stringify({items:bill.map(item => ({productId:item.productId, quantity:item.quantity}))})
    });
    bill = [];
    renderBill();
    $("customerName").value = "";
    notify(`Sale #${result.id} completed successfully.`);
    showReceipt(result, billSnapshot, customerName);
    await loadProducts();
    await loadDashboard();
    fillBillProductSelect();
  } catch (error) { notify(error.message, true); }
  finally { button.disabled = false; }
}

// "Basmati Rice × 2", one chip per product on the bill
function saleProductChips(items) {
  if (!items.length) return `<span class="muted">—</span>`;
  return `<div class="sale-products">` + items.map(item => {
    const name = item.product ? item.product.name : "Unknown product";
    return `<span class="product-chip">${escapeHtml(name)} × ${item.quantity}</span>`;
  }).join("") + `</div>`;
}

async function loadSales() {
  try {
    const sales = await api("/sales");
    $("salesTable").innerHTML = sales.length ? sales.map(s => {
      const items = s.items || [];
      const itemCount = items.reduce((n, item) => n + item.quantity, 0);
      return `
      <tr>
        <td>#${s.id}</td>
        <td>${new Date(s.createdAt).toLocaleString("en-IN")}</td>
        <td>${saleProductChips(items)}</td>
        <td>${itemCount} item(s)</td>
        <td><b>${money(s.total)}</b></td>
      </tr>`;
    }).join("")
      : `<tr><td colspan="5" class="empty-state">No sales recorded yet.</td></tr>`;
  } catch (error) { notify(error.message, true); }
}

// Show the logged-in owner's name in the header and greeting
async function loadOwner() {
  try {
    const owner = await api("/auth/me");
    const name = owner.fullName || owner.username;
    $("ownerName").textContent = name;
    $("ownerAvatar").textContent = name.charAt(0).toUpperCase();
    $("welcomeTitle").textContent = `Good day, ${name}`;
  } catch (error) { /* header keeps its defaults */ }
}

document.addEventListener("click", event => {
  const nav = event.target.closest("[data-page]");
  if (nav) showPage(nav.dataset.page);
  const go = event.target.closest("[data-go]");
  if (go) showPage(go.dataset.go);
  const edit = event.target.closest("[data-edit]");
  if (edit) openProductModal(products.find(p => p.id === Number(edit.dataset.edit)));
  const del = event.target.closest("[data-delete]");
  if (del) deleteProduct(Number(del.dataset.delete));
  const remove = event.target.closest("[data-remove-bill]");
  if (remove) { bill.splice(Number(remove.dataset.removeBill), 1); renderBill(); }
});

$("addProductBtn").addEventListener("click", () => openProductModal());
$("closeModal").addEventListener("click", closeProductModal);
$("cancelModal").addEventListener("click", closeProductModal);
$("productModal").addEventListener("click", event => { if (event.target === $("productModal")) closeProductModal(); });
$("productForm").addEventListener("submit", saveProduct);
$("productSearch").addEventListener("input", event => loadProducts(event.target.value.trim()));
$("addBillItem").addEventListener("click", addBillItem);
$("completeSale").addEventListener("click", completeSale);
$("printBill").addEventListener("click", () => window.print());
$("closeReceipt").addEventListener("click", closeReceipt);
$("refreshInventory").addEventListener("click", loadInventory);
$("refreshSales").addEventListener("click", loadSales);

$("todayDate").textContent = new Date().toLocaleDateString("en-IN", {day:"numeric", month:"long", year:"numeric"});
renderBill();
loadOwner();
showPage("dashboard");
